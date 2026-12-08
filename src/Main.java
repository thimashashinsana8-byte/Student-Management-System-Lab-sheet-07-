
import javax.swing.SwingUtilities;
import controller.StudentController;
import ui.StudentFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentController controller = new StudentController();
            StudentFrame frame = new StudentFrame(controller);
            frame.setVisible(true);
        });
    }
}