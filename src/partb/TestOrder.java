package partb;

public class TestOrder {
    private static int idCounter = 0;

    private final int id;
    private final TestType type;
    private final long createdTime;
    private final String clinic;

    public TestOrder(String clinic, TestType type) {
        this.id = idCounter++;
        this.clinic = clinic;
        this.type = type;
        this.createdTime = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public TestType getType() {
        return type;
    }

    public long getCreatedTime() {
        return createdTime;
    }

    public String getClinic() {
        return clinic;
    }

    public long getAge() {
        return System.currentTimeMillis() - createdTime;
    }

    @Override
    public String toString() {
        return "Order[" + id + "," + type + "," + clinic + "]";
    }
}
