package dev.backrooms.layout;

public record Box(int minX, int minZ, int maxX, int maxZ) {
    public static final Box ARRIVAL = new Box(Floors.ARRIVAL_X - 64, Floors.ARRIVAL_Z - 64, Floors.ARRIVAL_X + 64, Floors.ARRIVAL_Z + 64);

    public static Box spanning(int x1, int z1, int x2, int z2) {
        return new Box(Math.min(x1, x2), Math.min(z1, z2), Math.max(x1, x2), Math.max(z1, z2));
    }

    public boolean contains(int x, int z) {
        return x >= this.minX && x <= this.maxX && z >= this.minZ && z <= this.maxZ;
    }

    public boolean intersects(Box other) {
        return this.minX <= other.maxX && this.maxX >= other.minX && this.minZ <= other.maxZ && this.maxZ >= other.minZ;
    }

    public Box grow(int amount) {
        return new Box(this.minX - amount, this.minZ - amount, this.maxX + amount, this.maxZ + amount);
    }

    public int width() {
        return this.maxX - this.minX + 1;
    }

    public int depth() {
        return this.maxZ - this.minZ + 1;
    }
}
