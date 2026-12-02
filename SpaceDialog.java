import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.event.*;
/** 확인창, 설정, 도감 등의 공통 우주 팝업 디자인. */
public class SpaceDialog extends JDialog {
    private final JPanel content=new JPanel();
    private int result=-1;
    public SpaceDialog(JFrame owner,AssetManager assets,String title,JComponent body,String... options) {
        super(owner,true);
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Windows의 투명 창 합성 오류를 피하기 위해 불투명 창을 사용한다.
        setBackground(new Color(18,12,43));
        JPanel surface=new JPanel(new BorderLayout(8,12)) {
            protected void paintComponent(Graphics graphics) {
                Graphics2D g=(Graphics2D)graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                super.paintComponent(graphics);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                RoundRectangle2D r=new RoundRectangle2D.Float(12,25,w-24,h-38,52,52);
                Shape originalClip=g.getClip();
                g.clip(r);
                g.drawImage(assets.image("ui/space.png"),0,0,w,h,null);
                g.setPaint(new GradientPaint(0,25,new Color(153,100,213,180),0,h,new Color(62,34,110,230)));
                g.fill(r);
                g.setClip(originalClip);
                for(int i=8;i>0;i--) {
                    g.setStroke(new BasicStroke(i));
                    g.setColor(new Color(218,159,255,borderAlpha(i)));
                    g.draw(r);
                }
                g.setStroke(new BasicStroke(2));
                g.setColor(new Color(247,220,255));
                g.draw(r);
                g.drawImage(assets.planet(256),w/2-40,0,80,80,null);
                g.dispose();
            }
        };
        surface.setOpaque(true);
        surface.setBackground(new Color(18,12,43));
        surface.setBorder(BorderFactory.createEmptyBorder(70,34,30,34));
        JLabel heading=new JLabel(title,SwingConstants.CENTER);
        heading.setForeground(new Color(255,236,255));
        heading.setFont(new Font("Dialog",Font.BOLD,23));
        surface.add(heading,BorderLayout.NORTH);
        body.setOpaque(false);
        surface.add(body,BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.CENTER,9,4));
        buttons.setOpaque(false);
        for(int i=0;i<options.length;i++) {
            final int n=i;
            JellyButton b=new JellyButton(options[i],symbolFor(options[i]),Math.max(105,options[i].length()*14+35),46);
            if(i==options.length-1 && options.length>1)b.putClientProperty("pink",true);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    result=n;
                    dispose();
                }
            });
            buttons.add(b);
        }
        surface.add(buttons,BorderLayout.SOUTH);
        setContentPane(surface);
        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        },KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setSize(Math.max(390,getWidth()),Math.max(260,getHeight()));
        // 모서리를 잘라 기존 둥근 팝업 외곽을 유지한다.
        if (getGraphicsConfiguration().getDevice().isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSPARENT)) {
            Area outline=new Area(new RoundRectangle2D.Float(8,21,getWidth()-16,getHeight()-30,60,60));
            outline.add(new Area(new Ellipse2D.Float(getWidth()/2-42,0,84,85)));
            setShape(outline);
        }
        setLocationRelativeTo(owner);
    }
    private int borderAlpha(int i) {
        if(i==1)return 255;
        return 24;
    }
    private String symbolFor(String option) {
        if(option.equals("HOME")) return "home";
        if(option.equals("RESTART")) return "new";
        if(option.equals("SETTING")) return "settings";
        if(option.equals("RESUME") || option.equals("YES")) return "play";
        if(option.equals("CANCEL")) return "cancel";
        return "";
    }
    public int ask() {
        setVisible(true);
        return result;
    }
    public static JLabel text(String html) {
        JLabel l=new JLabel("<html><div style='text-align:center'>"+html.replace("\n","<br>")+"</div></html>",SwingConstants.CENTER);
        l.setForeground(new Color(255,237,255));
        l.setFont(new Font("Dialog",Font.BOLD,16));
        return l;
    }
}
