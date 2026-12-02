package net.aitokoto.aether.block.component.stairs;

import net.aitokoto.aether.block.property.AetherBlockPropertyTypes;
import net.aitokoto.aether.block.property.enums.AetherStairShape;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.property.enums.MinecraftCardinalDirection;
import org.allaymc.api.block.property.enums.MinecraftVerticalHalf;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.math.voxelshape.VoxelShape;
import org.allaymc.server.block.type.CustomBlockStateDefinition.Transformation;

import java.util.List;
import java.util.Locale;

public final class AetherStairsHelper {
    private static final List<MinecraftCardinalDirection> DIRECTION_ORDER = List.of(
            MinecraftCardinalDirection.NORTH,
            MinecraftCardinalDirection.EAST,
            MinecraftCardinalDirection.SOUTH,
            MinecraftCardinalDirection.WEST
    );

    private static final Box BOTTOM_HALF = new Box(0, 0, 0, 1, 0.5, 1);
    private static final Box TOP_SOUTH_HALF = new Box(0, 0.5, 0.5, 1, 1, 1);
    private static final Box TOP_SOUTH_WEST_QUARTER = new Box(0, 0.5, 0.5, 0.5, 1, 1);
    private static final Box TOP_NORTH_WEST_QUARTER = new Box(0, 0.5, 0, 0.5, 1, 0.5);
    private static final Box TOP_SOUTH_EAST_QUARTER = new Box(0.5, 0.5, 0.5, 1, 1, 1);

    private AetherStairsHelper() {
    }

    public static boolean isAetherStair(BlockState state) {
        var blockType = state.getBlockType();
        return blockType.hasProperty(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION)
                && blockType.hasProperty(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF)
                && blockType.hasProperty(AetherBlockPropertyTypes.STAIRS_SHAPE);
    }

    public static BlockState resolveStairState(Block block) {
        var currentState = block.getBlockState();
        if (!isAetherStair(currentState)) {
            return currentState;
        }

        var currentDirection = currentState.getPropertyValue(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION);
        var currentHalf = currentState.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF);
        var baseDirections = RelativeDirections.from(currentDirection);
        var adjustedDirections = baseDirections.forHalf(currentHalf);

        var backward = getNeighborInfo(block, currentDirection, RelativeDirection.BACKWARD, currentHalf);
        if (shouldSetTurn1(backward, baseDirections, adjustedDirections)) {
            return withResolvedStair(currentState, AetherStairShape.TURN, adjustedDirections.forward());
        }
        if (shouldSetTurn2(backward, baseDirections, adjustedDirections)) {
            return withResolvedStair(currentState, AetherStairShape.TURN, adjustedDirections.right());
        }

        var forward = getNeighborInfo(block, currentDirection, RelativeDirection.FORWARD, currentHalf);
        if (shouldSetCorner1(forward, baseDirections, adjustedDirections)) {
            return withResolvedStair(currentState, AetherStairShape.CORNER, adjustedDirections.forward());
        }
        if (shouldSetCorner2(forward, baseDirections, adjustedDirections)) {
            return withResolvedStair(currentState, AetherStairShape.CORNER, adjustedDirections.right());
        }

        return withResolvedStair(currentState, AetherStairShape.SINGLE, currentDirection);
    }

    public static VoxelShape createCollisionShape(BlockState state) {
        var stairShape = state.getPropertyValue(AetherBlockPropertyTypes.STAIRS_SHAPE);
        var direction = state.getPropertyValue(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION);
        var half = state.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF);
        var transformation = createTransformation(direction, half);

        var builder = VoxelShape.builder();
        addBox(builder, transform(BOTTOM_HALF, transformation));
        switch (stairShape) {
            case SINGLE -> addBox(builder, transform(TOP_SOUTH_HALF, transformation));
            case CORNER -> addBox(builder, transform(TOP_SOUTH_WEST_QUARTER, transformation));
            case TURN -> {
                addBox(builder, transform(TOP_NORTH_WEST_QUARTER, transformation));
                addBox(builder, transform(TOP_SOUTH_EAST_QUARTER, transformation));
            }
        }
        return builder.build();
    }

    public static String geometryIdentifier(
            MinecraftCardinalDirection direction,
            MinecraftVerticalHalf half
    ) {
        var geometryDirection = geometryDirection(direction);
        return "geometry.aether.stair."
                + geometryDirection.name().toLowerCase(Locale.ROOT)
                + "."
                + half.name().toLowerCase(Locale.ROOT);
    }

    public static Transformation createTransformation(
            MinecraftCardinalDirection direction,
            MinecraftVerticalHalf half
    ) {
        var builder = Transformation.builder();
        var rotationY = horizontalRotation(direction);
        if (half == MinecraftVerticalHalf.TOP) {
            builder.rx(180);
            rotationY = normalizeRotation(rotationY + 180);
        }
        return builder.ry(rotationY).build();
    }

    private static void addBox(VoxelShape.VoxelShapeBuilder builder, Box box) {
        builder.solid(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    private static Box transform(Box box, Transformation transformation) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (double x : new double[]{box.minX, box.maxX}) {
            for (double y : new double[]{box.minY, box.maxY}) {
                for (double z : new double[]{box.minZ, box.maxZ}) {
                    var transformed = transformPoint(x, y, z, transformation);
                    minX = Math.min(minX, transformed[0]);
                    minY = Math.min(minY, transformed[1]);
                    minZ = Math.min(minZ, transformed[2]);
                    maxX = Math.max(maxX, transformed[0]);
                    maxY = Math.max(maxY, transformed[1]);
                    maxZ = Math.max(maxZ, transformed[2]);
                }
            }
        }

        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static double[] transformPoint(double x, double y, double z, Transformation transformation) {
        double cx = x - 0.5;
        double cy = y - 0.5;
        double cz = z - 0.5;

        var rx = normalizeRotation(transformation.rx());
        if (rx != 0) {
            double nextY;
            double nextZ;
            switch (rx) {
                case 90 -> {
                    nextY = -cz;
                    nextZ = cy;
                }
                case 180 -> {
                    nextY = -cy;
                    nextZ = -cz;
                }
                case 270 -> {
                    nextY = cz;
                    nextZ = -cy;
                }
                default -> throw new IllegalStateException("Unexpected X rotation: " + rx);
            }
            cy = nextY;
            cz = nextZ;
        }

        var ry = normalizeRotation(transformation.ry());
        if (ry != 0) {
            double nextX;
            double nextZ;
            switch (ry) {
                case 90 -> {
                    nextX = cz;
                    nextZ = -cx;
                }
                case 180 -> {
                    nextX = -cx;
                    nextZ = -cz;
                }
                case 270 -> {
                    nextX = -cz;
                    nextZ = cx;
                }
                default -> throw new IllegalStateException("Unexpected Y rotation: " + ry);
            }
            cx = nextX;
            cz = nextZ;
        }

        var rz = normalizeRotation(transformation.rz());
        if (rz != 0) {
            double nextX;
            double nextY;
            switch (rz) {
                case 90 -> {
                    nextX = -cy;
                    nextY = cx;
                }
                case 180 -> {
                    nextX = -cx;
                    nextY = -cy;
                }
                case 270 -> {
                    nextX = cy;
                    nextY = -cx;
                }
                default -> throw new IllegalStateException("Unexpected Z rotation: " + rz);
            }
            cx = nextX;
            cy = nextY;
        }

        return new double[]{
                cx + 0.5 + transformation.tx(),
                cy + 0.5 + transformation.ty(),
                cz + 0.5 + transformation.tz()
        };
    }

    private static int normalizeRotation(int rotation) {
        var normalized = rotation % 360;
        if (normalized < 0) {
            normalized += 360;
        }
        return normalized;
    }

    private static BlockState withResolvedStair(
            BlockState currentState,
            AetherStairShape stairShape,
            MinecraftCardinalDirection direction
    ) {
        return currentState
                .setPropertyValue(AetherBlockPropertyTypes.STAIRS_SHAPE, stairShape)
                .setPropertyValue(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION, direction);
    }

    private static boolean shouldSetTurn1(
            NeighborInfo backward,
            RelativeDirections baseDirections,
            RelativeDirections adjustedDirections
    ) {
        return backward.matches(AetherStairShape.SINGLE, baseDirections.left())
                || backward.matches(AetherStairShape.TURN, adjustedDirections.left())
                || backward.matches(AetherStairShape.CORNER, adjustedDirections.forward());
    }

    private static boolean shouldSetTurn2(
            NeighborInfo backward,
            RelativeDirections baseDirections,
            RelativeDirections adjustedDirections
    ) {
        return backward.matches(AetherStairShape.SINGLE, baseDirections.right())
                || backward.matches(AetherStairShape.CORNER, adjustedDirections.right())
                || backward.matches(AetherStairShape.TURN, adjustedDirections.backward());
    }

    private static boolean shouldSetCorner1(
            NeighborInfo forward,
            RelativeDirections baseDirections,
            RelativeDirections adjustedDirections
    ) {
        return forward.matches(AetherStairShape.SINGLE, baseDirections.left())
                || forward.matches(AetherStairShape.CORNER, adjustedDirections.left())
                || forward.matches(AetherStairShape.TURN, adjustedDirections.forward());
    }

    private static boolean shouldSetCorner2(
            NeighborInfo forward,
            RelativeDirections baseDirections,
            RelativeDirections adjustedDirections
    ) {
        return forward.matches(AetherStairShape.SINGLE, baseDirections.right())
                || forward.matches(AetherStairShape.TURN, adjustedDirections.right())
                || forward.matches(AetherStairShape.CORNER, adjustedDirections.backward());
    }

    private static NeighborInfo getNeighborInfo(
            Block block,
            MinecraftCardinalDirection direction,
            RelativeDirection relativeDirection,
            MinecraftVerticalHalf half
    ) {
        var neighbor = getRelativeBlock(block, direction, relativeDirection);
        var neighborState = neighbor.getBlockState();
        if (!isAetherStair(neighborState)) {
            return NeighborInfo.NONE;
        }
        if (neighbor.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF) != half) {
            return NeighborInfo.NONE;
        }

        return new NeighborInfo(
                neighbor.getPropertyValue(AetherBlockPropertyTypes.STAIRS_SHAPE),
                neighbor.getPropertyValue(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION)
        );
    }

    private static int horizontalRotation(MinecraftCardinalDirection direction) {
        return switch (geometryDirection(direction)) {
            case NORTH -> 0;
            case EAST -> 270;
            case SOUTH -> 180;
            case WEST -> 90;
        };
    }

    private static MinecraftCardinalDirection geometryDirection(MinecraftCardinalDirection direction) {
        return switch (direction) {
            case EAST -> MinecraftCardinalDirection.WEST;
            case WEST -> MinecraftCardinalDirection.EAST;
            default -> direction;
        };
    }

    private static Block getRelativeBlock(
            Block block,
            MinecraftCardinalDirection direction,
            RelativeDirection relativeDirection
    ) {
        var absoluteDirection = getRelativeDirection(direction, relativeDirection);
        return switch (absoluteDirection) {
            case NORTH -> block.offsetPos(0, 0, 1);
            case SOUTH -> block.offsetPos(0, 0, -1);
            case EAST -> block.offsetPos(-1, 0, 0);
            case WEST -> block.offsetPos(1, 0, 0);
        };
    }

    private static MinecraftCardinalDirection getRelativeDirection(
            MinecraftCardinalDirection direction,
            RelativeDirection relativeDirection
    ) {
        return rotateDirection(direction, switch (relativeDirection) {
            case FORWARD -> 0;
            case BACKWARD -> 2;
            case LEFT -> -1;
            case RIGHT -> 1;
        });
    }

    private static MinecraftCardinalDirection rotateDirection(MinecraftCardinalDirection direction, int offset) {
        int index = DIRECTION_ORDER.indexOf(direction);
        if (index < 0) {
            return direction;
        }
        return DIRECTION_ORDER.get(Math.floorMod(index + offset, DIRECTION_ORDER.size()));
    }

    private enum RelativeDirection {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT
    }

    private record RelativeDirections(
            MinecraftCardinalDirection forward,
            MinecraftCardinalDirection backward,
            MinecraftCardinalDirection left,
            MinecraftCardinalDirection right
    ) {
        private static RelativeDirections from(MinecraftCardinalDirection direction) {
            return new RelativeDirections(
                    getRelativeDirection(direction, RelativeDirection.FORWARD),
                    getRelativeDirection(direction, RelativeDirection.BACKWARD),
                    getRelativeDirection(direction, RelativeDirection.LEFT),
                    getRelativeDirection(direction, RelativeDirection.RIGHT)
            );
        }

        private RelativeDirections forHalf(MinecraftVerticalHalf half) {
            if (half == MinecraftVerticalHalf.BOTTOM) {
                return this;
            }
            return new RelativeDirections(left, right, backward, forward);
        }
    }

    private record NeighborInfo(AetherStairShape shape, MinecraftCardinalDirection direction) {
        private static final NeighborInfo NONE = new NeighborInfo(null, null);

        private boolean matches(AetherStairShape expectedShape, MinecraftCardinalDirection expectedDirection) {
            return shape == expectedShape && direction == expectedDirection;
        }
    }

    private record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
    }
}
