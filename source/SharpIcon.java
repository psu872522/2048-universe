import javax.swing.Icon;
import java.awt.*;
import java.awt.image.BufferedImage;
/** 화면의 실제 배율에서 원본 이미지를 직접 그리는 아이콘. */
public class SharpIcon implements Icon {
    private final BufferedImage image;
    private final int width, height;
    public SharpIcon(BufferedImage image, int width, int height) {
        this.image = image;
        this.width = width;
        if (height < 0) this.height = Math.round((float)width * image.getHeight() / image.getWidth());
        else this.height = height;
    }
    public int getIconWidth() { return width; }
    public int getIconHeight() { return height; }
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(image, x, y, width, height, c);
        g.dispose();
    }
}
