public class PointCharge {
    private double x;
    private double y;
    private double size;
    private boolean dynamic;
    private boolean subtract;

    /**
     *
     * @param x x coordinate of the center of the charge
     * @param y y coordinate of the center of the charge
     * @param size size of the charge in Coulombs
     */
    public PointCharge(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    /**
     * @param x x coordinate of the center of the charge
     * @param y y coordinate of the center of the charge
     * @param size size of the charge in Coulombs
     * @param dynamic determines if the charge should change size with time
     * @param subtract determines whether the time function is subtracted or added to the static size
     */
    public PointCharge(double x, double y, double size, boolean dynamic, boolean subtract) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.dynamic = dynamic;
        this.subtract = subtract;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSize() {
        if (dynamic) {
            double time = (System.currentTimeMillis() % 10000) / 1000.0; // time in seconds
            if (subtract) {
                return size - (0.5 * Math.sin(Math.PI * time / 2));
            } else return size + (0.5 * Math.sin(Math.PI * time / 2));
        }

        return size;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setSize(double size) {
        this.size = size;
    }
}
