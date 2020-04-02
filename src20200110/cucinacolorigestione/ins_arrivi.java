package cucinacolorigestione;

import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import my.metodi.*;

public class ins_arrivi extends javax.swing.JFrame
{
    public ins_arrivi(String s)
    {
	initComponents();
	met.centerFrame(this);
	this.setVisible(true);

	s_id = s;
	run();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jtf_qta = new javax.swing.JTextField();
        jcb_equal = new javax.swing.JCheckBox();
        jcb_colorante = new javax.swing.JComboBox();
        jButton2 = new javax.swing.JButton();
        jp_lotto1 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jtf_lotto1 = new javax.swing.JTextField();
        jb_add1 = new javax.swing.JButton();
        jb_lotti1 = new javax.swing.JButton();
        jl_qta1 = new javax.swing.JLabel();
        jp_lotto2 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jtf_lotto2 = new javax.swing.JTextField();
        jb_add3 = new javax.swing.JButton();
        jb_put4 = new javax.swing.JButton();
        jb_lotti2 = new javax.swing.JButton();
        jl_qta2 = new javax.swing.JLabel();
        jp_lotto3 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jb_put5 = new javax.swing.JButton();
        jb_lotti3 = new javax.swing.JButton();
        jtf_lotto3 = new javax.swing.JTextField();
        jl_qta3 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jtf_qta_prec = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jtf_qta_ordine_totale = new javax.swing.JTextField();
        jtf_qta_ordine = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jb_annulla = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jdcDataArrivoBolla = new com.toedter.calendar.JDateChooser();
        jb_show_ordine = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Arrivi");
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel1.setText("Nome prodotto");

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel2.setText("Arrivo");

        jtf_qta.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta.setFocusable(false);
        jtf_qta.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_qtaFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_qtaFocusLost(evt);
            }
        });
        jtf_qta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_qtaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_qtaKeyReleased(evt);
            }
        });

        jcb_equal.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jcb_equal.setText("Aggiorna ordine");

        jcb_colorante.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jcb_colorante.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jcb_coloranteItemStateChanged(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton2.setText("INSERISCI");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton2MousePressed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel5.setText("Lotto");
        jLabel5.setMaximumSize(new java.awt.Dimension(46, 25));
        jLabel5.setMinimumSize(new java.awt.Dimension(46, 25));

        jtf_lotto1.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_lotto1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_lotto1FocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_lotto1FocusLost(evt);
            }
        });
        jtf_lotto1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_lotto1KeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_lotto1KeyReleased(evt);
            }
        });

        jb_add1.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jb_add1.setText("+");
        jb_add1.setMaximumSize(new java.awt.Dimension(59, 39));
        jb_add1.setMinimumSize(new java.awt.Dimension(59, 39));
        jb_add1.setPreferredSize(new java.awt.Dimension(59, 39));
        jb_add1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_add1MousePressed(evt);
            }
        });

        jb_lotti1.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_lotti1.setText("SCATOLE");
        jb_lotti1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_lotti1MousePressed(evt);
            }
        });

        jl_qta1.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N

        javax.swing.GroupLayout jp_lotto1Layout = new javax.swing.GroupLayout(jp_lotto1);
        jp_lotto1.setLayout(jp_lotto1Layout);
        jp_lotto1Layout.setHorizontalGroup(
            jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jl_qta1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jp_lotto1Layout.createSequentialGroup()
                        .addComponent(jtf_lotto1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(38, 38, 38)
                        .addComponent(jb_lotti1, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45)
                        .addComponent(jb_add1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jp_lotto1Layout.setVerticalGroup(
            jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jtf_lotto1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jb_lotti1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jp_lotto1Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jp_lotto1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jb_add1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addComponent(jl_qta1, javax.swing.GroupLayout.DEFAULT_SIZE, 20, Short.MAX_VALUE)
                .addGap(13, 13, 13))
        );

        jLabel9.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel9.setText("Lotto");
        jLabel9.setMaximumSize(new java.awt.Dimension(46, 25));
        jLabel9.setMinimumSize(new java.awt.Dimension(46, 25));

        jtf_lotto2.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_lotto2.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_lotto2FocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_lotto2FocusLost(evt);
            }
        });
        jtf_lotto2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_lotto2KeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_lotto2KeyReleased(evt);
            }
        });

        jb_add3.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jb_add3.setText("+");
        jb_add3.setMaximumSize(new java.awt.Dimension(50, 39));
        jb_add3.setMinimumSize(new java.awt.Dimension(50, 39));
        jb_add3.setPreferredSize(new java.awt.Dimension(50, 39));
        jb_add3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_add3MousePressed(evt);
            }
        });

        jb_put4.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jb_put4.setText("-");
        jb_put4.setMaximumSize(new java.awt.Dimension(59, 39));
        jb_put4.setMinimumSize(new java.awt.Dimension(59, 39));
        jb_put4.setPreferredSize(new java.awt.Dimension(59, 39));
        jb_put4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_put4MousePressed(evt);
            }
        });

        jb_lotti2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_lotti2.setText("SCATOLE");
        jb_lotti2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_lotti2MousePressed(evt);
            }
        });

        jl_qta2.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N

        javax.swing.GroupLayout jp_lotto2Layout = new javax.swing.GroupLayout(jp_lotto2);
        jp_lotto2.setLayout(jp_lotto2Layout);
        jp_lotto2Layout.setHorizontalGroup(
            jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jl_qta2, javax.swing.GroupLayout.DEFAULT_SIZE, 569, Short.MAX_VALUE)
                    .addGroup(jp_lotto2Layout.createSequentialGroup()
                        .addComponent(jtf_lotto2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(jb_lotti2, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44)
                        .addComponent(jb_add3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jb_put4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jp_lotto2Layout.setVerticalGroup(
            jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jtf_lotto2, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jb_lotti2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jp_lotto2Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jp_lotto2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jb_add3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jb_put4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addGap(19, 19, 19)
                .addComponent(jl_qta2, javax.swing.GroupLayout.DEFAULT_SIZE, 18, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel11.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel11.setText("Lotto");
        jLabel11.setMaximumSize(new java.awt.Dimension(46, 25));
        jLabel11.setMinimumSize(new java.awt.Dimension(46, 25));

        jb_put5.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jb_put5.setText("-");
        jb_put5.setMaximumSize(new java.awt.Dimension(59, 39));
        jb_put5.setMinimumSize(new java.awt.Dimension(59, 39));
        jb_put5.setPreferredSize(new java.awt.Dimension(59, 39));
        jb_put5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_put5MousePressed(evt);
            }
        });

        jb_lotti3.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_lotti3.setText("SCATOLE");
        jb_lotti3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_lotti3MousePressed(evt);
            }
        });

        jtf_lotto3.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_lotto3.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_lotto3FocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_lotto3FocusLost(evt);
            }
        });
        jtf_lotto3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_lotto3KeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_lotto3KeyReleased(evt);
            }
        });

        jl_qta3.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N

        javax.swing.GroupLayout jp_lotto3Layout = new javax.swing.GroupLayout(jp_lotto3);
        jp_lotto3.setLayout(jp_lotto3Layout);
        jp_lotto3Layout.setHorizontalGroup(
            jp_lotto3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jp_lotto3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jl_qta3, javax.swing.GroupLayout.DEFAULT_SIZE, 569, Short.MAX_VALUE)
                    .addGroup(jp_lotto3Layout.createSequentialGroup()
                        .addComponent(jtf_lotto3, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(38, 38, 38)
                        .addComponent(jb_lotti3, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45)
                        .addComponent(jb_put5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jp_lotto3Layout.setVerticalGroup(
            jp_lotto3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_lotto3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_lotto3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jp_lotto3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jtf_lotto3)
                        .addComponent(jb_lotti3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jb_put5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addComponent(jl_qta3, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel3.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel3.setText("Qta arrivo precedente");

        jtf_qta_prec.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta_prec.setFocusable(false);
        jtf_qta_prec.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_qta_precFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_qta_precFocusLost(evt);
            }
        });
        jtf_qta_prec.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_qta_precKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_qta_precKeyReleased(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel4.setText("Qta arrivo totale");

        jtf_qta_ordine_totale.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta_ordine_totale.setFocusable(false);
        jtf_qta_ordine_totale.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_qta_ordine_totaleFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_qta_ordine_totaleFocusLost(evt);
            }
        });
        jtf_qta_ordine_totale.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_qta_ordine_totaleKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_qta_ordine_totaleKeyReleased(evt);
            }
        });

        jtf_qta_ordine.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_qta_ordine.setFocusable(false);
        jtf_qta_ordine.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jtf_qta_ordineFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jtf_qta_ordineFocusLost(evt);
            }
        });
        jtf_qta_ordine.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jtf_qta_ordineKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_qta_ordineKeyReleased(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel6.setText("Qta arrivo attuale");

        jLabel7.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel7.setText("Ordine");

        jb_annulla.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_annulla.setText("ANNULLA");
        jb_annulla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_annullaMousePressed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel8.setText("Data arrivo ");

        jdcDataArrivoBolla.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jb_show_ordine.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_show_ordine.setText("VISUALIZZA ORDINE");
        jb_show_ordine.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_show_ordineMousePressed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jb_annulla, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jb_show_ordine, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jp_lotto1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jp_lotto2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jp_lotto3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jdcDataArrivoBolla, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jcb_colorante, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(137, 137, 137)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 17, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jtf_qta_ordine_totale, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jtf_qta, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jtf_qta_prec, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(37, 37, 37)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jtf_qta_ordine, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(jcb_equal))
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jcb_colorante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel8)
                    .addComponent(jdcDataArrivoBolla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jp_lotto1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jp_lotto2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jp_lotto3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jtf_qta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jtf_qta_prec, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jtf_qta_ordine_totale, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jcb_equal)
                    .addComponent(jtf_qta_ordine, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jb_annulla, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jb_show_ordine, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jtf_lotto1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto1KeyPressed
    }//GEN-LAST:event_jtf_lotto1KeyPressed

    private void jtf_lotto1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto1KeyReleased
    }//GEN-LAST:event_jtf_lotto1KeyReleased

    private void jtf_qtaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qtaKeyPressed
    }//GEN-LAST:event_jtf_qtaKeyPressed

    private void jtf_qtaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qtaKeyReleased
    }//GEN-LAST:event_jtf_qtaKeyReleased

    private void jb_add1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_add1MousePressed
	jp_lotto2.setVisible(true);
	jp_lotto2.setEnabled(true);
    }//GEN-LAST:event_jb_add1MousePressed

    private void jtf_qtaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qtaFocusLost
    }//GEN-LAST:event_jtf_qtaFocusLost

    private void jtf_lotto1FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto1FocusLost
    }//GEN-LAST:event_jtf_lotto1FocusLost

    private void jtf_lotto1FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto1FocusGained
    }//GEN-LAST:event_jtf_lotto1FocusGained

    private void jtf_qtaFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qtaFocusGained
    }//GEN-LAST:event_jtf_qtaFocusGained

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
	if (jtf_lotto1.getText().isEmpty()){
            JOptionPane.showMessageDialog(this,
                "Inserire il primo numero lotto.",
                "Attenzione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (jtf_lotto2.getText().isEmpty() && jp_lotto2.isEnabled()){
            JOptionPane.showMessageDialog(this,
                "Inserire il secondo numero lotto.",
                "Attenzione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (jtf_lotto2.getText().isEmpty() && jp_lotto3.isEnabled()){
            JOptionPane.showMessageDialog(this,
                "Inserire il terzo numero lotto.",
                "Attenzione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (jdcDataArrivoBolla.getDate() == null){
            JOptionPane.showMessageDialog(this,
                "Inserire la data di arrivo.",
                "Attenzione",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    boolean b_qta_tot = true;
	    boolean b_qta_temp = true;
	    boolean b_data_temp = false;
	    boolean b_prodotto = true;
	    boolean b_lotto = true;

	    Vector v_sql = new Vector();

	    try
	    {
		Integer.parseInt(jtf_qta_ordine_totale.getText());
	    }
	    catch (java.lang.NumberFormatException e)
	    {
		b_qta_tot = false;
	    }

	    if (jdcDataArrivoBolla.getDate() != null)
	    {
		System.out.println("data " + jdcDataArrivoBolla.getDate());
		b_data_temp = true;
	    }

	    String s_codice_prodotto = (String) jcb_colorante.getSelectedItem();

	    if (s_codice_prodotto.equals(""))
		b_prodotto = false;
	    
	    try
	    {
		s_codice_prodotto = s_codice_prodotto.split(" ")[0].toUpperCase();
	    }
	    catch (java.lang.ArrayIndexOutOfBoundsException e)
	    {
		b_prodotto = false;
	    }

	    Vector v_lotto = new Vector();
	    Vector v_qta = new Vector();

	    v_lotto.add(jtf_lotto1.getText().toUpperCase().trim());
	    v_qta.add(jl_qta1.getText());

	    if (jp_lotto2.isEnabled() == true)
	    {
		v_lotto.add(jtf_lotto2.getText().toUpperCase().trim());
		v_qta.add(jl_qta2.getText());

		if (jp_lotto3.isEnabled() == true)
		{
		    v_lotto.add(jtf_lotto3.getText().toUpperCase().trim());
		    v_qta.add(jl_qta3.getText());
		}
	    }

	    if (jcb_equal.isSelected() == true)
	    {
		String s_update_ordine
			= "Update prodotti_ordine "
			+ " SET qta_ordine = " + i_peso_tot_ordine_att
			+ " WHERE id = " + s_id + " AND "
			+ " id_prodotto = '" + s_codice_prodotto + "'";
		
		v_sql.add(s_update_ordine);
	    }

	    for (int i = 0; i < v_lotto.size(); i++)
	    {
		String s_temp_lotto = (String) v_lotto.get(i);

		if (s_temp_lotto.equals(""))
		    s_temp_lotto = "n.d.";

		int i_len_lotti = 0;

		if (ab_qta[i][0] != 0)
		    i_len_lotti++;
		
		if (ab_qta[i][1] != 0)
		    i_len_lotti++;
		
		if (ab_qta[i][2] != 0)
		    i_len_lotti++;

		for (int j = 0; j < i_len_lotti; j++)
		{
		    String i_insert_magazzino_in = ""
			    + "INSERT INTO prodotti_in ("
			    + "codice_prodotto, lotto, numero_lotti, id_ordine,"
			    + "peso_lotto, data_arrivo, data_arrivo_bolla, codice_fornitore)"
			    + " VALUES ('" + s_codice_prodotto + "','"
			    + s_temp_lotto + "',"
			    + ab_qta[i][j] + ", " + s_id + "," + ab_peso[i][j]
			    + ",'" + met.getTimestampNow("all") + "','"
			    + met.getDataENG(jdcDataArrivoBolla.getDate()) + "'"
                            + ",'" + i_codice_fornitore + "')";

		    System.out.println(i_insert_magazzino_in);
		    v_sql.add(i_insert_magazzino_in);
		}
	    }

	    if (b_lotto && b_prodotto && b_data_temp )
	    {
		System.out.println(v_sql.size());
		boolean b_check = false;
		System.out.println("insert");
		for (int i = 0; i < v_sql.size(); i++)
		    
		{
		    b_check = conPG.update((String) v_sql.get(i)) > 0;

		    System.out.println(v_sql.get(i));
		}

		if (b_check == true)
		{
		    JOptionPane.showMessageDialog(this,
			    "Inserimento effettuato correttamente",
			    "OK",
			    JOptionPane.INFORMATION_MESSAGE);
		    this.dispose();
		}
		else
		    JOptionPane.showMessageDialog(this,
			    "Inserimento non effettuato",
			    "Attenzione",
			    JOptionPane.ERROR_MESSAGE);
	    }
	    else if (b_prodotto == false)
		JOptionPane.showMessageDialog(this,
			"Selezionare il prodotto",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    else if (b_lotto == false)
		JOptionPane.showMessageDialog(this,
			"Selezionare il lotto del colorante",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    else if (b_data_temp == false)
		JOptionPane.showMessageDialog(this,
			"Selezionare la data della bolla",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    else if (b_qta_temp == false)
		JOptionPane.showMessageDialog(this,
			"Inserire un numero correetto di lotti del prodotto",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    else if (b_qta_tot == false)
		JOptionPane.showMessageDialog(this,
			"Inserire la quantità totale del lotto del prodotto",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);

	    conPG.close();
	}
	catch (SQLException ex)
	{
	    JOptionPane.showMessageDialog(this,
		    "Errore: " + ex.getMessage(),
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	}
    }//GEN-LAST:event_jButton2MousePressed

    private void clear()
    {
	try
	{
	    jcb_colorante.setSelectedIndex(0);
	}
	catch (java.lang.StackOverflowError e)
	{
	}
	
	jtf_lotto1.setText("");
	jtf_lotto2.setText("");
	jtf_lotto3.setText("");

	jp_lotto2.setEnabled(false);
	jp_lotto2.setVisible(false);

	jp_lotto3.setEnabled(false);
	jp_lotto3.setVisible(false);

	jtf_qta.setText("0");
	jtf_qta_prec.setText("0");
	jtf_qta_ordine_totale.setText("0");
	jtf_qta_ordine.setText("0");

	jl_qta1.setText("");
	jl_qta2.setText("");
	jl_qta3.setText("");
    }

    private void jtf_lotto2FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto2FocusGained
    }//GEN-LAST:event_jtf_lotto2FocusGained

    private void jtf_lotto2FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto2FocusLost
    }//GEN-LAST:event_jtf_lotto2FocusLost

    private void jtf_lotto2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto2KeyPressed
    }//GEN-LAST:event_jtf_lotto2KeyPressed

    private void jtf_lotto2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto2KeyReleased
    }//GEN-LAST:event_jtf_lotto2KeyReleased

    private void jb_add3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_add3MousePressed
	for (int i = 0; i < 3; i++)
	    for (int j = 0; j < 3; j++)
	    {
		System.out.println(i + " - " + j + " -> " + ab_peso[i][j]);
		System.out.println(i + " - " + j + " -> " + ab_qta[i][j]);
	    }

	jp_lotto3.setVisible(true);
	jp_lotto3.setEnabled(true);

    }//GEN-LAST:event_jb_add3MousePressed

    private void jtf_lotto3FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto3FocusGained
    }//GEN-LAST:event_jtf_lotto3FocusGained

    private void jtf_lotto3FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_lotto3FocusLost
    }//GEN-LAST:event_jtf_lotto3FocusLost

    private void jtf_lotto3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto3KeyPressed
    }//GEN-LAST:event_jtf_lotto3KeyPressed

    private void jtf_lotto3KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_lotto3KeyReleased
    }//GEN-LAST:event_jtf_lotto3KeyReleased

    private void jb_put4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_put4MousePressed
	jp_lotto2.setEnabled(false);
	jp_lotto2.setVisible(false);
    }//GEN-LAST:event_jb_put4MousePressed

    private void jb_put5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_put5MousePressed
	jp_lotto3.setEnabled(false);
	jp_lotto3.setVisible(false);
    }//GEN-LAST:event_jb_put5MousePressed

    private void jb_lotti1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_lotti1MousePressed
	lotti a = new lotti(this, true);

	String s_qta_1 = "";

	s_qta_1 = "n° " + a.getQta1() + " di " + a.getPeso1() + " Kg.";

	ab_peso[0][0] = a.getPeso1();
	ab_qta[0][0] = a.getQta1();

	if (a.getQta2() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta2() + " di " + a.getPeso2() + " Kg.";
	    ab_peso[0][1] = a.getPeso2();
	    ab_qta[0][1] = a.getQta2();
	}
	
	if (a.getQta3() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta3() + " di " + a.getPeso3() + " Kg.";
	    ab_peso[0][2] = a.getPeso3();
	    ab_qta[0][2] = a.getQta3();
	}
	
	jl_qta1.setText(s_qta_1);

	i_peso_tot_ordine_att = Integer.parseInt(jtf_qta.getText()) - i_peso_tot_1;
	i_peso_tot_1 = a.getQta1() * a.getPeso1() + a.getQta2() * a.getPeso2() + a.getQta3() * a.getPeso3();

	i_peso_tot_ordine_att = i_peso_tot_ordine_att + i_peso_tot_1;

	jtf_qta.setText(i_peso_tot_ordine_att + "");

	i_peso_tot_ordine_att = i_ordine_prec + i_peso_tot_ordine_att;

	jtf_qta_ordine_totale.setText(i_peso_tot_ordine_att + "");
    }//GEN-LAST:event_jb_lotti1MousePressed

    private void jb_lotti2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_lotti2MousePressed
	lotti a = new lotti(this, true);

	String s_qta_1 = "";

	s_qta_1 = "n° " + a.getQta1() + " di " + a.getPeso1() + " Kg.";

	ab_peso[1][0] = a.getPeso1();
	ab_qta[1][0] = a.getQta1();

	if (a.getQta2() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta2() + " di " + a.getPeso2() + " Kg.";
	    ab_peso[1][1] = a.getPeso2();
	    ab_qta[1][1] = a.getQta2();
	}
	
	if (a.getQta3() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta3() + " di " + a.getPeso3() + " Kg.";
	    ab_peso[1][2] = a.getPeso3();
	    ab_qta[1][2] = a.getQta3();
	}
	
	jl_qta2.setText(s_qta_1);

	i_peso_tot_ordine_att = Integer.parseInt(jtf_qta.getText()) - i_peso_tot_2;
	i_peso_tot_2 = a.getQta1() * a.getPeso1() + a.getQta2() * a.getPeso2() + a.getQta3() * a.getPeso3();

	i_peso_tot_ordine_att = i_peso_tot_ordine_att + i_peso_tot_2;

	jtf_qta.setText(i_peso_tot_ordine_att + "");

	i_peso_tot_ordine_att = i_ordine_prec + i_peso_tot_ordine_att;

	jtf_qta_ordine_totale.setText(i_peso_tot_ordine_att + "");
    }//GEN-LAST:event_jb_lotti2MousePressed

    private void jb_lotti3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_lotti3MousePressed
	lotti a = new lotti(this, true);

	String s_qta_1 = "";

	s_qta_1 = "n° " + a.getQta1() + " di " + a.getPeso1() + " Kg.";

	ab_peso[2][0] = a.getPeso1();
	ab_qta[2][0] = a.getQta1();

	if (a.getQta2() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta2() + " di " + a.getPeso2() + " Kg.";
	    ab_peso[2][1] = a.getPeso2();
	    ab_qta[2][1] = a.getQta2();
	}
	
	if (a.getQta3() != 0)
	{
	    s_qta_1 = s_qta_1 + " - n° " + a.getQta3() + " di " + a.getPeso3() + " Kg.";
	    ab_peso[2][2] = a.getPeso3();
	    ab_qta[2][2] = a.getQta3();
	}
	
	jl_qta3.setText(s_qta_1);

	i_peso_tot_ordine_att = Integer.parseInt(jtf_qta.getText()) - i_peso_tot_3;
	i_peso_tot_3 = a.getQta1() * a.getPeso1() + a.getQta2() * a.getPeso2() + a.getQta3() * a.getPeso3();

	i_peso_tot_ordine_att = i_peso_tot_ordine_att + i_peso_tot_3;

	jtf_qta.setText(i_peso_tot_ordine_att + "");

	i_peso_tot_ordine_att = i_ordine_prec + i_peso_tot_ordine_att;

	jtf_qta_ordine_totale.setText(i_peso_tot_ordine_att + "");
    }//GEN-LAST:event_jb_lotti3MousePressed

    private void jtf_qta_precFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_precFocusGained
    }//GEN-LAST:event_jtf_qta_precFocusGained

    private void jtf_qta_precFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_precFocusLost
    }//GEN-LAST:event_jtf_qta_precFocusLost

    private void jtf_qta_precKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_precKeyPressed
    }//GEN-LAST:event_jtf_qta_precKeyPressed

    private void jtf_qta_precKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_precKeyReleased
    }//GEN-LAST:event_jtf_qta_precKeyReleased

    private void jcb_coloranteItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jcb_coloranteItemStateChanged
	if (jcb_colorante.getSelectedIndex() == 0)
	    clear();
	else
	{
	    String s_col = ((String) jcb_colorante.getSelectedItem()).split("-")[0].trim();
	    
            
	    
	    try
	    {
		i_ordine_prec = Integer.parseInt((String) ht_ordini_prec.get(s_col));
		jtf_qta_prec.setText(i_ordine_prec + "");
		jtf_qta_ordine_totale.setText(
			Integer.parseInt((String) ht_ordini_prec.get(s_col)) + "");
		jtf_qta_ordine.setText(
			Integer.parseInt((String) ht_ordine.get(s_col)) + "");
	    }
	    catch (NumberFormatException e)
	    {
	    }
	}
    }//GEN-LAST:event_jcb_coloranteItemStateChanged

    private void jtf_qta_ordine_totaleFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_ordine_totaleFocusGained
    }//GEN-LAST:event_jtf_qta_ordine_totaleFocusGained

    private void jtf_qta_ordine_totaleFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_ordine_totaleFocusLost
    }//GEN-LAST:event_jtf_qta_ordine_totaleFocusLost

    private void jtf_qta_ordine_totaleKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_ordine_totaleKeyPressed
    }//GEN-LAST:event_jtf_qta_ordine_totaleKeyPressed

    private void jtf_qta_ordine_totaleKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_ordine_totaleKeyReleased
    }//GEN-LAST:event_jtf_qta_ordine_totaleKeyReleased

    private void jtf_qta_ordineFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_ordineFocusGained
    }//GEN-LAST:event_jtf_qta_ordineFocusGained

    private void jtf_qta_ordineFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jtf_qta_ordineFocusLost
    }//GEN-LAST:event_jtf_qta_ordineFocusLost

    private void jtf_qta_ordineKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_ordineKeyPressed
    }//GEN-LAST:event_jtf_qta_ordineKeyPressed

    private void jtf_qta_ordineKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_qta_ordineKeyReleased
    }//GEN-LAST:event_jtf_qta_ordineKeyReleased

    private void jb_annullaMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_annullaMousePressed
	this.dispose();
    }//GEN-LAST:event_jb_annullaMousePressed

    private void jb_show_ordineMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_show_ordineMousePressed
    {//GEN-HEADEREND:event_jb_show_ordineMousePressed
	ordine_crea_no c = new ordine_crea_no(Integer.parseInt(s_id), true);
    }//GEN-LAST:event_jb_show_ordineMousePressed

    public void run()
    {
	jp_lotto3.setEnabled(false);
	jp_lotto2.setEnabled(false);
	jp_lotto2.setVisible(false);
	jp_lotto3.setVisible(false);

	for (int i = 0; i < 3; i++)
	    for (int j = 0; j < 3; j++)
	    {
		ab_peso[i][j] = 0;
		ab_qta[i][j] = 0;
	    }

	jtf_qta.setText("0");

	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    
	    String s_select_col = "SELECT  a.nome, a.codice, ap2f.codice_fornitore, "
		    + " sum(numero_lotti*peso_lotto), "
		    + " o.qta_ordine "
		    + " from prodotti_ordine o"
		    + " left join prodotti_in i"
		    + " on i.codice_prodotto = o.id_prodotto "
		    + " and o.id = i.id_ordine AND o.codice_fornitore = i.codice_fornitore "
		    + " inner join archivio_prodotti a"
		    + " on a.codice = o.id_prodotto "
                    + " INNER JOIN archivio_prodotti2fornitore ap2f ON a.codice = ap2f.codice_prodotto "
                    + " AND ap2f.codice_fornitore = o.codice_fornitore "
		    + " where o.id = " + s_id
		    + " group by a.codice, a.nome,o.qta_ordine,o.qta_arrivo,  a.nome,o.data_ordine, ap2f.codice_fornitore"
		    + " having sum(numero_lotti*peso_lotto) is Null or sum(numero_lotti*peso_lotto) <> o.qta_ordine"
		    + " order by a.codice, a.nome";
            System.out.println(s_select_col);
	    Vector v_par_col = new Vector();
	    v_par_col.add("nome");
	    v_par_col.add("codice");
            v_par_col.add("codice fornitore");
	    v_par_col.add("qta arrivata prec");
	    v_par_col.add("qta ordine");

	    jcb_colorante.addItem(" ");

	    Vector v_res_col = conPG.getResult(s_select_col, v_par_col);

	    for (int i = 0; i < v_res_col.size(); i++)
	    {
		Hashtable ht = (Hashtable) v_res_col.get(i);
                
                if (i == 0){
                    String s_codice_fornitore = ht.get("codice fornitore").toString();
                    i_codice_fornitore = Integer.parseInt(s_codice_fornitore);
                }
		jcb_colorante.addItem(ht.get("codice") + " - "
			+ ht.get("nome"));
		String s_qta_arr_prec = (String) ht.get("qta arrivata prec");

		if (s_qta_arr_prec == null || s_qta_arr_prec.equals("") == true)
		    s_qta_arr_prec = "0";

		ht_ordini_prec.put(ht.get("codice"), s_qta_arr_prec);
		ht_ordine.put(ht.get("codice"), ht.get("qta ordine"));
	    }

	    conPG.close();
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(ins_arrivi.class.getName()).log(Level.SEVERE, null, ex);
	}
    }

    private String s_id = "";

    private int[][] ab_qta = new int[3][3];
    private int[][] ab_peso = new int[3][3];

    private Metodi met = new Metodi();
    private MetodiAS metAS = new MetodiAS();

    private int i_numero_lotti = 0;

    private Hashtable ht_ordini_prec = new Hashtable();
    private Hashtable ht_ordine = new Hashtable();

    private int i_peso_tot_1 = 0;
    private int i_peso_tot_3 = 0;
    private int i_peso_tot_2 = 0;
    private int i_peso_tot_ordine_att = 0;
    private int i_ordine_prec = 0;
    private int i_codice_fornitore = 0;

    private String dbTifas = SwitchDB.getIstance().getDbTifas();

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JButton jb_add1;
    private javax.swing.JButton jb_add3;
    private javax.swing.JButton jb_annulla;
    private javax.swing.JButton jb_lotti1;
    private javax.swing.JButton jb_lotti2;
    private javax.swing.JButton jb_lotti3;
    private javax.swing.JButton jb_put4;
    private javax.swing.JButton jb_put5;
    private javax.swing.JButton jb_show_ordine;
    private javax.swing.JComboBox jcb_colorante;
    private javax.swing.JCheckBox jcb_equal;
    private com.toedter.calendar.JDateChooser jdcDataArrivoBolla;
    private javax.swing.JLabel jl_qta1;
    private javax.swing.JLabel jl_qta2;
    private javax.swing.JLabel jl_qta3;
    private javax.swing.JPanel jp_lotto1;
    private javax.swing.JPanel jp_lotto2;
    private javax.swing.JPanel jp_lotto3;
    private javax.swing.JTextField jtf_lotto1;
    private javax.swing.JTextField jtf_lotto2;
    private javax.swing.JTextField jtf_lotto3;
    private javax.swing.JTextField jtf_qta;
    private javax.swing.JTextField jtf_qta_ordine;
    private javax.swing.JTextField jtf_qta_ordine_totale;
    private javax.swing.JTextField jtf_qta_prec;
    // End of variables declaration//GEN-END:variables
}