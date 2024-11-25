public class PointCharge {
    private double x, y, size;
    private final double defX, defY, defSize;
    private boolean dynamic = false, subtract;

    /**
     *
     * @param x x coordinate of the center of the charge
     * @param y y coordinate of the center of the charge
     * @param size size of the charge in Coulombs
     */
    public PointCharge(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.defX = x;
        this.defY = y;
        this.size = size;
        this.defSize = size;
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
        this.defX = x;
        this.defY = y;
        this.size = size;
        this.defSize = size;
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

    public void upSize() {
        if (this.size == -0.5) {
            this.size = 0.5;
        } else if (this.size <= 4.75) { // max size +- 5 C
            this.size += 0.25;
        }
    }

    public void downSize() {
        if (this.size == 0.5) { // min size +- 0.5 C
            this.size = -0.5;
        } else if (this.size >= -4.75) {
            this.size -= 0.25;
        }
    }

    public void reset() {
        setX(defX);
        setY(defY);
        setSize(defSize);
    }
}
