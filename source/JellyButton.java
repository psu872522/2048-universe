import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
/** 기본 Swing 버튼 대신 Java2D로 젤리 모양을 그리는 버튼. */
public class JellyButton extends JButton {
    private final String symbol;
    public JellyButton(String title, String symbol, int width, int height) {
        super(title);
        this.symbol=symbol;
        setPreferredSize(new Dimension(width,height));
        setMaximumSize(new Dimension(width,height));
        setMinimumSize(new Dimension(width,height));
        setFont(new Font("Dialog",Font.BOLD,15));
        setForeground(new Color(255,247,255));
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.CENTER_ALIGNMENT);
    }
    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean pressed=getModel().isArmed()&&getModel().isPressed();
        boolean hover=getModel().isRollover();
        float w=getWidth()-6f,h=getHeight()-8f;
        if(w<=0||h<=0) {
            g.dispose();
            return;
        }
        if(pressed) {
            g.translate(getWidth()/2.0,getHeight()/2.0);
            g.scale(.96,.94);
            g.translate(-getWidth()/2.0,-getHeight()/2.0);
        }
        RoundRectangle2D shape=new RoundRectangle2D.Float(3,3,w,h,h,h);
        g.setColor(new Color(13,8,31,100));
        g.fill(new RoundRectangle2D.Float(3,6,w,h,h,h));
        boolean pink=Boolean.TRUE.equals(getClientProperty("pink"));
        Color top, mid, dark, bottom;
        if(pink) {
            top=new Color(240,161,224);
            mid=new Color(159,74,152);
            dark=new Color(104,40,110);
            bottom=new Color(238,141,209);
        } else {
            if(hover) {
                top=new Color(205,158,241);
                mid=new Color(104,73,164);
            } else {
                top=new Color(160,119,203);
                mid=new Color(79,52,131);
            }
            dark=new Color(55,36,103);
            bottom=new Color(161,103,186);
        }
        // 네 개의 색상 지점을 유지해 기존 버튼의 광택을 그대로 표현한다.
        g.setPaint(new LinearGradientPaint(0,3,0,3+h,new float[] {
            0,.24f,.62f,1
        },new Color[] {
            top,mid,dark,bottom
        }));
        g.fill(shape);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(new Color(235,204,255,210));
        g.draw(shape);
        Shape originalClip=g.getClip();
        g.clip(shape);
        g.setPaint(new GradientPaint(0,4,new Color(255,245,255,135),0,16,new Color(255,255,255,0)));
        g.fill(new RoundRectangle2D.Float(8,5,w-10,h*.44f,h,h));
        g.setClip(originalClip);
        g.setColor(new Color(255,255,255,180));
        g.fill(new Ellipse2D.Float(12,9,8,3));
        g.setFont(getFont());
        FontMetrics fm=g.getFontMetrics();
        int tw=fm.stringWidth(getText());
        int icon=0;
        int gap=0;
        if(!symbol.isEmpty()) {
            icon=18;
            gap=7;
        }
        int x=(getWidth()-tw-icon-gap)/2;
        int y=(getHeight()-icon)/2-1;
        if(icon>0)drawIcon(g,x,y,icon);
        if(isEnabled())g.setColor(getForeground());
        else g.setColor(new Color(178,160,193));
        g.drawString(getText(),x+icon+gap,(getHeight()-fm.getHeight())/2+fm.getAscent()-1);
        if(hasFocus()) {
            g.setColor(new Color(255,224,133));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new RoundRectangle2D.Float(1,1,getWidth()-2,getHeight()-3,h+4,h+4));
        }
        g.dispose();
    }
    private void drawIcon(Graphics2D base,int x,int y,int size) {
        Graphics2D g=(Graphics2D)base.create();
        g.translate(x,y);
        g.scale(size/24.0,size/24.0);
        g.setColor(new Color(255,224,138));
        g.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        Path2D p=new Path2D.Double();
        switch(symbol) {
            case "cancel":g.drawLine(5,5,19,19);
            g.drawLine(19,5,5,19);
            break;
            case "play": p.moveTo(6,3);
            p.lineTo(21,12);
            p.lineTo(6,21);
            p.closePath();
            g.fill(p);
            break;
            case "home":p.moveTo(2,11);
            p.lineTo(12,2);
            p.lineTo(22,11);
            g.draw(p);
            g.drawRoundRect(5,10,14,12,2,2);
            g.drawRect(10,15,4,7);
            break;
            case "new":g.drawArc(3,3,18,18,35,290);
            p.moveTo(21,3);
            p.lineTo(21,10);
            p.lineTo(14,10);
            g.draw(p);
            break;
            case "book":g.drawRoundRect(2,4,20,16,3,3);
            g.drawLine(12,5,12,19);
            g.drawLine(5,9,9,9);
            g.drawLine(15,9,19,9);
            break;
            case "settings":for(int i=0;i<8;i++) {
                double a=i*Math.PI/4;
                g.draw(new Line2D.Double(12+8*Math.cos(a),12+8*Math.sin(a),12+11*Math.cos(a),12+11*Math.sin(a)));
            }
            g.drawOval(4,4,16,16);
            g.drawOval(9,9,6,6);
            break;
        }
        g.dispose();
    }
}
