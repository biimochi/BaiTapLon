public class Cities {
    private int id; //chi so cua thanh pho
    private double x; //toa do y
    private double y; //toa do x
    private String name; //ten thanh pho

    public Cities(int id, double x, double y, String name){
        this.id = id;
        this.x = x;
        this.y = y;
        this.name = name;
    }

    public Cities(int id, double x, double y) {
        this(id, x, y, "City_" + id);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    //Khoang cach giua 2 thanh pho
    public double Distance(Cities other){
        double distanceX = this.x - other.x;
        double distanceY = this.y - other.y;
        return Math.sqrt(distanceX * distanceX + distanceY * distanceY);
    }

    @Override
    public String toString() {
        return name + "(" + id + ")";
    }
}
