import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {
            System.out.println("DB Connected Successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
