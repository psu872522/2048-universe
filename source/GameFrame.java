import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
/** 게임 화면, 버튼 이벤트, 점수 및 화면 전환을 담당한다. */
public class GameFrame extends JFrame {
    private final C2048 game=new C2048();
    private final AssetManager assets=new AssetManager();
    private final SaveManager save=new SaveManager();
    private final JPanel cards=new JPanel(new CardLayout());
    private final BoardPanel board=new BoardPanel();
    private final JLabel stats=new JLabel(), notice=new JLabel(" ",SwingConstants.CENTER);
    private long animationStart;
    private boolean playing=false, won=false, modal=false;
    private final Timer animation=new Timer(16,new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            board.repaint();
            if(System.currentTimeMillis()-animationStart>260)((Timer)e.getSource()).stop();
        }
    });
    public GameFrame() {
        super("2048 UNIVERSE");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(610,790);
        setMinimumSize(new Dimension(480,740));
        setLocationRelativeTo(null);
        try {
            save.load(game);
        } catch(IOException e) {
            message("SAVE", "저장 파일을 읽을 수 없습니다. 새 게임을 시작하세요.");
        }
        cards.add(menu(),"menu");
        cards.add(gameScreen(),"game");
        setContentPane(cards);
        bind("LEFT",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                move(0);
            }
        });
        bind("RIGHT",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                move(1);
            }
        });
        bind("UP",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                move(2);
            }
        });
        bind("DOWN",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                move(3);
            }
        });
        bind("ESCAPE",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pause();
            }
        });
        bind("control N",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                start(true);
            }
        });
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if(confirm("EXIT","게임을 종료할까요?")) {
                    persist();
                    dispose();
                }
            }
        });
    }
    // 방향키가 버튼에 포커스되어 있어도 동작하도록 창 전체에 키를 연결한다.
    private void bind(String key,ActionListener action) {
        JRootPane p=getRootPane();
        p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),key);
        p.getActionMap().put(key,new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if(!modal)action.actionPerformed(e);
            }
        });
    }
    private void showCard(String s) {
        ((CardLayout)cards.getLayout()).show(cards,s);
    }
    private JPanel background() {
        return new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D imageGraphics=(Graphics2D)g.create();
                imageGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                imageGraphics.drawImage(assets.image("ui/space.png"),0,0,getWidth(),getHeight(),null);
                imageGraphics.dispose();
            }
        };
    }
    private JLabel imageLabel(String file,int w,int h) {
        JLabel l=new JLabel(new SharpIcon(assets.image("ui/"+file+".png"),w,h));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    private JButton artButton(String file,String label,ActionListener action) {
        JButton b=new JButton(new SharpIcon(assets.image("ui/"+file+".png"),250,-1));
        b.setMargin(new Insets(0,0,0,0));
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setToolTipText(label);
        b.getAccessibleContext().setAccessibleName(label);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        return b;
    }
    private JButton button(String title,ActionListener action) {
        String symbol = "settings";
        if (title.equals("홈")) symbol = "home";
        else if (title.equals("새 게임")) symbol = "new";
        else if (title.equals("도감")) symbol = "book";
        JButton b = new JellyButton(title, symbol, 102, 43);
        b.addActionListener(action);
        return b;
    }
    // 메인 메뉴 이미지 버튼을 배치한다.
    private JPanel menu() {
        JPanel p=background();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.add(Box.createVerticalGlue());
        p.add(imageLabel("logo",420,165));
        p.add(Box.createVerticalStrut(8));
        p.add(artButton("play","새 게임",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                start(true);
            }
        }));
        p.add(artButton("resume","이어하기",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                start(false);
            }
        }));
        p.add(artButton("challenge","도전 모드",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                chooseChallenge();
            }
        }));
        p.add(artButton("collection","천체 도감",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                collection();
            }
        }));
        p.add(artButton("record","플레이 기록",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                records();
            }
        }));
        p.add(artButton("setting","설정",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                settings();
            }
        }));
        p.add(artButton("exit","종료",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispatchEvent(new WindowEvent(GameFrame.this,WindowEvent.WINDOW_CLOSING));
            }
        }));
        p.add(Box.createVerticalGlue());
        return p;
    }
    // 게임 화면: 상단 점수, 중앙 행성, 하단 메뉴.
    private JPanel gameScreen() {
        JPanel p=background();
        p.setLayout(new BorderLayout(0,5));
        JPanel top=new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top,BoxLayout.Y_AXIS));
        top.add(imageLabel("logo",320,126));
        stats.setForeground(Color.WHITE);
        stats.setFont(new Font("Dialog",Font.BOLD,17));
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(stats);
        notice.setForeground(new Color(255,222,123));
        notice.setFont(new Font("Dialog",Font.BOLD,17));
        notice.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(notice);
        p.add(top,BorderLayout.NORTH);
        p.add(board,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.CENTER,8,12));
        bottom.setOpaque(false);
        bottom.add(button("홈",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                home();
            }
        }));
        bottom.add(button("새 게임",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                start(true);
            }
        }));
        bottom.add(button("도감",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                collection();
            }
        }));
        bottom.add(button("설정",new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                settings();
            }
        }));
        p.add(bottom,BorderLayout.SOUTH);
        return p;
    }
    // 모든 팝업에서 동일한 우주 디자인을 사용한다.
    private int dialog(String title,JComponent body,String... options) {
        boolean previous=modal;
        modal=true;
        try {
            return new SpaceDialog(this,assets,title,body,options).ask();
        } finally {
            modal=previous;
        }
    }
    private void message(String title,String text) {
        dialog(title,SpaceDialog.text(text),"OK");
    }
    private boolean confirm(String title,String text) {
        return dialog(title,SpaceDialog.text(text),"CANCEL","YES")==1;
    }
    private void chooseChallenge() {
        int n=dialog("CHALLENGE MODE",SpaceDialog.text("제한된 이동 횟수로 최고 점수에 도전하세요.<br> EASY · 200 / NORMAL · 100 / HARD · 50"),"EASY","NORMAL","HARD");
        if(n>=0)newGame(n+1);
    }
    private void start(boolean fresh) {
        if(fresh) {
            int mode=0;
            if(playing)mode=save.challenge.mode();
            newGame(mode);
            return;
        }
        if(!save.active) {
            message("RESUME","저장된 게임이 없습니다.");
            return;
        }
        enterGame();
    }
    private void newGame(int mode) {
        if(save.active&&!game.isGameOver()&&!confirm("NEW GAME","진행 중인 게임을 초기화할까요?"))return;
        game.init();
        save.challenge.start(mode);
        save.games++;
        save.active=true;
        enterGame();
    }
    private void enterGame() {
        playing=true;
        won=game.max()>=2048;
        notice.setText("← ↑ ↓ → 방향키로 이동");
        refresh();
        showCard("game");
        persist();
    }
    private void pause() {
        if(!playing)return;
        int n=dialog("GAME PAUSE",SpaceDialog.text("잠시 쉬어 가세요."),"RESUME","RESTART","HOME","SETTING");
        if(n==1)start(true);
        if(n==2)home();
        if(n==3)settings();
    }
    private void home() {
        playing=false;
        persist();
        showCard("menu");
    }
    // 한 번의 방향키 입력을 처리하고 성공한 이동만 차감 및 저장한다.
    private void move(int d) {
        if(modal||!playing||!save.active||game.isGameOver()||save.challenge.exhausted())return;
        boolean changed;
        if(d==0)changed=game.left();
        else if(d==1)changed=game.right();
        else if(d==2)changed=game.up();
        else changed=game.down();
        if(!changed)return;
        save.challenge.moved(true);
        animationStart=System.currentTimeMillis();
        animation.restart();
        int combo=game.getCombo();
        if(combo>1)notice.setText("✦ COMBO × "+combo+" ✦");
        else if(combo==1)notice.setText("MERGE!");
        else notice.setText(" ");
        refresh();
        boolean over=game.isGameOver()||save.challenge.exhausted();
        if(over)save.active=false;
        persist();
        if(!won&&game.max()>=2048) {
            won=true;
            int n=dialog("CONGRATULATIONS!",SpaceDialog.text("블랙홀 발견! 2048 달성!<br>현재 점수: "+game.getScore()),"CONTINUE","HOME");
            if(n==1) {
                home();
                return;
            }
        }
        if(over) {
            int n=dialog("GAME OVER",SpaceDialog.text(gameOverText()+"<br>최종 점수: "+game.getScore()),"RESTART","HOME");
            if(n==0)newGame(save.challenge.mode());
            else home();
        }
    }
    private String gameOverText() {
        if(save.challenge.exhausted())return "이동 횟수를 모두 사용했어요!";
        return "더 이상 이동할 수 없어요!";
    }
    // 현재 점수, 최고 기록, 도감 진행 상태를 갱신한다.
    private void refresh() {
        int m=save.challenge.mode();
        save.modeBest[m]=Math.max(save.modeBest[m],game.getScore());
        save.best=save.modeBest[0];
        save.discovered=Math.max(save.discovered,game.max());
        String text="SCORE  "+game.getScore()+"     BEST  "+save.modeBest[m];
        if(m!=0)text+="     MOVES  "+save.challenge.remaining();
        stats.setText(text);
        board.repaint();
    }
    // 현재 게임과 기록을 파일에 저장한다.
    private void persist() {
        try {
            save.save(game);
        } catch(IOException e) {
            notice.setText("저장 실패: "+e.getMessage());
            System.err.println(e);
        }
    }
    private JCheckBox toggle(String title,boolean on) {
        JCheckBox b=new JCheckBox(title,on);
        b.setOpaque(false);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Dialog",Font.BOLD,17));
        return b;
    }
    // 숫자 표시 설정만 남긴다.
    private void settings() {
        JCheckBox numbers=toggle("숫자 표시",save.numbers);
        JPanel p=new JPanel(new GridLayout(0,1,8,8));
        p.add(numbers);
        if(dialog("SETTING",p,"CANCEL","SAVE")==1) {
            save.numbers=numbers.isSelected();
            persist();
            board.repaint();
        }
    }
    private void records() {
        String text="최대 타일: "+save.discovered+"<br>플레이 횟수: "+save.games;
        for(int i=0;i<4;i++)text+="<br>"+Challenge.NAMES[i]+" BEST: "+save.modeBest[i];
        dialog("RECORD",SpaceDialog.text(text),"OK");
    }
    // 최대 도달 숫자에 따라 도감 항목을 공개한다.
    private void collection() {
        JPanel p=new JPanel(new GridLayout(0,3,5,5));
        p.setOpaque(false);
        for(int i=0;i<11;i++) {
            boolean open=save.discovered>=AssetManager.VALUES[i];
            final int j=i;
            String name="미발견";
            if(open)name=AssetManager.NAMES[i];
            JButton l=new JellyButton(name,"",104,46);
            JPanel tile=new JPanel(new BorderLayout());
            tile.setOpaque(false);
            JLabel image=new JLabel();
            if(open)image.setIcon(new SharpIcon(assets.planet(AssetManager.VALUES[i]),58,58));
            image.setPreferredSize(new Dimension(60,60));
            tile.add(image);
            tile.add(l,BorderLayout.SOUTH);
            l.setEnabled(open);
            l.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    message(AssetManager.NAMES[j],AssetManager.FACTS[j]);
                }
            });
            p.add(tile);
        }
        dialog("COLLECTION",p,"OK");
    }
    private class BoardPanel extends JPanel {
        BoardPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(540,540));
        }
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int size=Math.min(getWidth()-24,getHeight()-12),cell=size/4,ox=(getWidth()-4*cell)/2,oy=(getHeight()-4*cell)/2;
            double t=Math.min(1,(System.currentTimeMillis()-animationStart)/260.0);
            for(int r=0;r<4;r++)for(int c=0;c<4;c++) {
                long v=game.get(r,c);
                if(v==0)continue;
                double scale=1;
                if(game.wasMerged(r,c)&&t<1)scale=1+0.18*Math.sin(Math.PI*t);
                int w=(int)(cell*.91*scale);
                int x=ox+c*cell+(cell-w)/2,y=oy+r*cell+(cell-w)/2;
                BufferedImage img=assets.planet(v);
                g.drawImage(img,x,y,w,w,null);
                if(save.numbers||v>2048) {
                    String text=Long.toString(v);
                    g.setFont(new Font("Dialog",Font.BOLD,Math.max(12,cell/7)));
                    int tw=g.getFontMetrics().stringWidth(text);
                    int tx=ox+c*cell+(cell-tw)/2,ty=oy+(r+1)*cell-4;
                    g.setColor(new Color(17,12,35,220));
                    g.fillRoundRect(tx-5,ty-g.getFontMetrics().getAscent(),tw+10,g.getFontMetrics().getHeight(),10,10);
                    g.setColor(Color.WHITE);
                    g.drawString(text,tx,ty);
                }
            }
            g.dispose();
        }
    }
}
