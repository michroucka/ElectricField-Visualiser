public class PointCharge {
    private double x;
    private double y;
    private int size;

    /**
     *
     * @param x x coordinate of the center of the charge
     * @param y y coordinate of the center of the charge
     * @param size size of the charge in Coulombs
     */
    public PointCharge(double x, double y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getSize() {
        return size;
    }
}
