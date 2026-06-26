package clothingstore;

public class ClothingStore {
    public static void main(String[] args) {
        System.out.println("Distributed Clothing Store System");
        System.out.println();
        System.out.println("Run the application components in separate terminals:");
        System.out.println("  java -cp out ServerSide.Resource1");
        System.out.println("  java -cp out ServerSide.Resource2");
        System.out.println("  java -cp out ClientSide.Branch1");
        System.out.println("  java -cp out ClientSide.Branch2");
        System.out.println("  java -cp out ClientSide.Branch3");
        System.out.println();
        System.out.println("Optional coordinator component:");
        System.out.println("  java -cp out Intermediate.Coordinator");
    }
}
