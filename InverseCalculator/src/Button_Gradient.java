
//import java.awt.AlphaComposite;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
//import java.util.Timer;
import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class Button_Gradient extends JButton {

    public Color color1 = Color.decode("#FF8C00");
    private String string1;

    /**
     * Get the value of string1
     *
     * @return the value of string1
     */
    public String getString1() {
        return string1;
    }

    /**
     * Set the value of string1
     *
     * @param string1 new value of string1
     */
    public void setString1(String string1) {
        this.string1 = string1;
    }


    public Color getColor1() {
        return color1;
    }

    public void setColor1(Color color1) {
        this.color1 = color1;
    }

    public Color getColor2() {
        return color2;
    }

    public void setColor2(Color color2) {
        this.color2 = color2;
    }
    
    public Color color2 = Color.decode("#C40234");
    private String string;

    /**
     * Get the value of string
     *
     * @return the value of string
     */
    public String getString() {
        return string;
    }

    /**
     * Set the value of string
     *
     * @param string new value of string
     */
    public void setString(String string) {
        this.string = string;
    }

    private Timer timer = null;
    private float alpha = 1f;
    private boolean mouseOver;

    public Button_Gradient() {
        setContentAreaFilled(false);
        setForeground(Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 20, 10, 20));
//        addMouseListener(new MouseAdapter() {
//            @Override
//            public void mouseEntered(MouseEvent me) {
//                mouseOver = true;
//                timer.start();
//
//            }
//
//            @Override
//            public void mouseExited(MouseEvent me) {
//                mouseOver=false;
//                timer.start();
//
//            }
//
//            @Override
//            public void mousePressed(MouseEvent me) {
//
//            }
//        });
//        timer = new Timer (40, newActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent ae) {
//                if (mouseOver) {
//                    if (alpha < 0.6f) {
//                        alpha += 0.5f;
//                        repaint();
//
//                    }
//                    else
//                {
//                    alpha=0.6f;
//                    timer.stop();
//                    repaint();
//                }
//
//                }
//                else
//                {
//                    if(alpha>0.3f)
//                {
//                    alpha-=0.5f;
//                    repaint();
//                }
//                    else
//                {
//                    alpha=0.3f ;
//                    timer.stop();
//                    repaint();
//                }
//                }
//            }
//
//});
//    
 timer = new Timer(40, new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent ae) {
            if (mouseOver) {
                if (alpha < 0.6f) {
                    alpha += 0.05f; // Gradually increase opacity
                    repaint();
                } else {
                    alpha = 0.6f; // Cap alpha
                    timer.stop();
                }
            } else {
                if (alpha > 0.3f) {
                    alpha -= 0.05f; // Gradually decrease opacity
                    repaint();
                } else {
                    alpha = 0.3f; // Minimum alpha
                    timer.stop();
                }
            }
        }
    });

    // Add mouse listeners to trigger the hover effect
    addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent me) {
            mouseOver = true;
            timer.start(); // Start animation
        }

        @Override
        public void mouseExited(MouseEvent me) {
            mouseOver = false;
            timer.start(); // Start animation
        }
    });
    
    
    
    
    
}
        
    
    @Override
    protected void paintComponent(Graphics grphcs) {
        int width = getWidth();
        int height = getHeight();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        g2.setColor(new Color(0, 0, 0, 0));
        g2.fillRect(0, 0, width, height);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        GradientPaint gra = new GradientPaint(0, 0, color1, width, 0, color2);
        g2.setPaint(gra);
        g2.fillRoundRect(0, 0, width, height, height, height);
        //Add style
        createStyle(g2);
        grphcs.drawImage(img, 0, 0, null);

        super.paintComponent(grphcs);
    }

    private void createStyle(Graphics2D g2) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 0.3f));
        int width = getWidth();
        int height = getHeight();
        GradientPaint gra = new GradientPaint(0, 0, Color.WHITE,0,height, new Color(255,255,255,60));
        g2.setPaint(gra);
        Path2D.Float f = new Path2D.Float();
        f.moveTo(0, 0);
        int controll = height + height / 2;
        f.curveTo(0, 0, width / 2, controll, width, 0);
        g2.fill(f);

    }

}
