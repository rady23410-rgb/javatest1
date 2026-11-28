class Area {
    void calculateArea(float side) {
        float area = side * side;
        System.out.println("Area Of Square: " + area + " sq units");
    }

    void calculateArea(float l, float w) {
        float area = l * w;
        System.out.println("Area Of Rectangle: " + area + " sq units");
    }

    void calculateArea(double r) {
        double area = 3.14 * r * r;
        System.out.println("Area Of Circle: " + area + " sq units");
    }
}

public class MethodOverloading {
    public static void main(String[] args) {
        Area s = new Area();
        s.calculateArea(6.1f);      // float → Square
        s.calculateArea(10, 22);    // 2 params → Rectangle
        s.calculateArea(6.1);       // double → Circle
    }
}