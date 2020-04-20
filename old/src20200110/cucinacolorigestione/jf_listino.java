package cucinacolorigestione;

import fornitore.FornitoreSing;
import frasi_rischio.FR_Show;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.swing.table.DefaultTableModel;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class jf_listino extends javax.swing.JFrame
{
    public jf_listino()
    {
	initComponents();

	jcb_uso.setSelected(true);

	//livelli accesso
	Propriety p = new Propriety();
	s_livello_accesso = p.getName();
	enable = mc.getValoreByParametro("accesso completo");

	if (s_livello_accesso.equals("pecci"))
	{
	    jb_print_etichetta_coloranrte.setEnabled(false);
	    jb_print_etichetta_coloranrte1.setEnabled(false);
	}
	else if (p.getName().equals("cc"))
	{
	    jb_print_etichetta_coloranrte.setEnabled(true);
	    jb_print_etichetta_coloranrte1.setEnabled(true);
	}
	else if (enable == null)
	{
	    jb_load_sds.setEnabled(false);
	    jb_load_st.setEnabled(false);
	    jb_print_etichetta_coloranrte.setEnabled(false);
	    jb_print_etichetta_coloranrte1.setEnabled(false);
	    jb_print_etichetta.setEnabled(false);
	    jb_print_etichetta2.setEnabled(false);
	}
	
	jta_ctw.setWrapStyleWord(true);
	jta_ctw.setLineWrap(true);

	jp_sicurezza.setVisible(false);
	jp_tecnica.setVisible(false);

	setDimensioneColonne();
	
	met.centerFrame(this);
	this.setVisible(true);
    }

    public jf_listino(String codice)
    {
	initComponents();

	jcb_uso.setSelected(true);

	//livelli accesso
	Propriety p = new Propriety();
	s_livello_accesso = p.getName();

	if (s_livello_accesso.equals("pecci"))
	{
	    jb_print_etichetta_coloranrte.setEnabled(false);
	    jb_print_etichetta_coloranrte1.setEnabled(false);
	}

	jta_ctw.setWrapStyleWord(true);
	jta_ctw.setLineWrap(true);

	jb_view_sds.setOpaque(false);
	jb_view_sds.setContentAreaFilled(false);
	jb_view_st.setOpaque(false);
	jb_view_st.setContentAreaFilled(false);

	jb_load_sds.setOpaque(false);
	jb_load_sds.setContentAreaFilled(false);
	jb_load_st.setOpaque(false);
	jb_load_st.setContentAreaFilled(false);

	jp_sicurezza.setVisible(false);
	jp_tecnica.setVisible(false);

	setProdottoSel(codice);

	met.centerFrame(this);
	this.setVisible(true);
    }

    private void setProdottoSel(String codice)
    {
	jtf_nome.setText(codice);

	ricercaColorante(jtf_nome.getText().toUpperCase());

	clear();

	jt_search.getSelectionModel().setSelectionInterval(0, 1);
	jt_searchMousePressed(null);
    }
    
    private void setDimensioneColonne()
    {
	int i_dim_codice = 120;
	int i_dim_nome = 420;
	int i_dim_fornitore = 300;
	
	met.setLarghezzaColonna(jt_search, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_search, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_search, i_dim_fornitore, "Fornitore");
	
	ArrayList<Integer> al_center = new ArrayList<>();
	
	al_center.add(0);
	
	met.centerTextInCol(jt_search, al_center);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jtf_nome = new javax.swing.JTextField();
        jcb_uso = new javax.swing.JCheckBox();
        jScrollPane2 = new javax.swing.JScrollPane();
        jta_ctw = new javax.swing.JTextArea();
        jb_print_etichetta3 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jb_print_etichetta2 = new javax.swing.JButton();
        jb_print_etichetta = new javax.swing.JButton();
        jb_print_etichetta_coloranrte = new javax.swing.JButton();
        jb_print_etichetta_coloranrte1 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jl_fornitore = new javax.swing.JLabel();
        jl_nome = new javax.swing.JLabel();
        jl_codice = new javax.swing.JLabel();
        jl_tipo = new javax.swing.JLabel();
        jl_prezzo = new javax.swing.JLabel();
        jl_scorta_minima = new javax.swing.JLabel();
        jl_v_msds = new javax.swing.JLabel();
        jb_print_etichetta4 = new javax.swing.JButton();
        jp_sicurezza = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jb_view_sds = new javax.swing.JButton();
        jb_load_sds = new javax.swing.JButton();
        jp_tecnica = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jb_view_st = new javax.swing.JButton();
        jb_load_st = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jt_search = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(878, 645));

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel1.setText("Nome prodotto");

        jtf_nome.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_nome.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jtf_nomeKeyReleased(evt);
            }
        });

        jcb_uso.setText("in uso");
        jcb_uso.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jcb_usoStateChanged(evt);
            }
        });

        jta_ctw.setColumns(20);
        jta_ctw.setFont(new java.awt.Font("Monospaced", 0, 15)); // NOI18N
        jta_ctw.setRows(5);
        jta_ctw.setFocusable(false);
        jta_ctw.setMargin(new java.awt.Insets(2, 10, 2, 2));
        jScrollPane2.setViewportView(jta_ctw);

        jb_print_etichetta3.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta3.setText("Normative");
        jb_print_etichetta3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichetta3MousePressed(evt);
            }
        });

        jb_print_etichetta2.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta2.setText("Stampa Etichetta Man");
        jb_print_etichetta2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichetta2MousePressed(evt);
            }
        });

        jb_print_etichetta.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta.setText("Stampa Foglio Cis");
        jb_print_etichetta.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichettaMousePressed(evt);
            }
        });

        jb_print_etichetta_coloranrte.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta_coloranrte.setText("Crea Etichetta Colorante Campione");
        jb_print_etichetta_coloranrte.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichetta_coloranrteMousePressed(evt);
            }
        });

        jb_print_etichetta_coloranrte1.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta_coloranrte1.setText("Crea Etichetta");
        jb_print_etichetta_coloranrte1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichetta_coloranrte1MousePressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jb_print_etichetta2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_print_etichetta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_print_etichetta_coloranrte, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 274, Short.MAX_VALUE)
                    .addComponent(jb_print_etichetta_coloranrte1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jb_print_etichetta_coloranrte)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jb_print_etichetta_coloranrte1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(jb_print_etichetta)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jb_print_etichetta2)
                .addContainerGap())
        );

        jl_fornitore.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_fornitore.setText("Fornitore:");

        jl_nome.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_nome.setText("Nome:");

        jl_codice.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_codice.setText("Codice:");

        jl_tipo.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_tipo.setText("Tipologia:");

        jl_prezzo.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_prezzo.setText("Prezzo:");
        jl_prezzo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jl_prezzo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jl_prezzoMousePressed(evt);
            }
        });

        jl_scorta_minima.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_scorta_minima.setText("Quantità ordine (Kg):");
        jl_scorta_minima.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jl_scorta_minima.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jl_scorta_minimaMousePressed(evt);
            }
        });

        jl_v_msds.setFont(new java.awt.Font("Verdana", 0, 15)); // NOI18N
        jl_v_msds.setText("Scheda di sicurezza:");
        jl_v_msds.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jl_v_msds.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jl_v_msdsMousePressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jl_fornitore, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 528, Short.MAX_VALUE)
                    .addComponent(jl_codice, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jl_nome, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jl_tipo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jl_prezzo)
                    .addComponent(jl_scorta_minima, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jl_v_msds, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jl_codice)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_nome)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_fornitore)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_tipo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_v_msds)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_prezzo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jl_scorta_minima)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jb_print_etichetta4.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jb_print_etichetta4.setText("Indicazioni di pericolo e consigli");
        jb_print_etichetta4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_print_etichetta4MousePressed(evt);
            }
        });

        jp_sicurezza.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jLabel2.setText("Scheda di sicurezza");

        jb_view_sds.setForeground(new java.awt.Color(255, 255, 255));
        jb_view_sds.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/visualizza.png"))); // NOI18N
        jb_view_sds.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jb_view_sds.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jb_view_sds.setMaximumSize(new java.awt.Dimension(52, 52));
        jb_view_sds.setMinimumSize(new java.awt.Dimension(52, 52));
        jb_view_sds.setPreferredSize(new java.awt.Dimension(30, 30));
        jb_view_sds.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_view_sdsMousePressed(evt);
            }
        });

        jb_load_sds.setForeground(new java.awt.Color(255, 255, 255));
        jb_load_sds.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/carica.png"))); // NOI18N
        jb_load_sds.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jb_load_sds.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jb_load_sds.setMaximumSize(new java.awt.Dimension(52, 52));
        jb_load_sds.setMinimumSize(new java.awt.Dimension(52, 52));
        jb_load_sds.setPreferredSize(new java.awt.Dimension(30, 30));
        jb_load_sds.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_load_sdsMousePressed(evt);
            }
        });

        javax.swing.GroupLayout jp_sicurezzaLayout = new javax.swing.GroupLayout(jp_sicurezza);
        jp_sicurezza.setLayout(jp_sicurezzaLayout);
        jp_sicurezzaLayout.setHorizontalGroup(
            jp_sicurezzaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_sicurezzaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jb_view_sds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jb_load_sds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jp_sicurezzaLayout.setVerticalGroup(
            jp_sicurezzaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_sicurezzaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_sicurezzaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jb_view_sds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jb_load_sds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jp_tecnica.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jLabel3.setText("Scheda tecnica");

        jb_view_st.setForeground(new java.awt.Color(255, 255, 255));
        jb_view_st.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/visualizza.png"))); // NOI18N
        jb_view_st.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jb_view_st.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jb_view_st.setMaximumSize(new java.awt.Dimension(52, 52));
        jb_view_st.setMinimumSize(new java.awt.Dimension(52, 52));
        jb_view_st.setPreferredSize(new java.awt.Dimension(30, 30));
        jb_view_st.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_view_stMousePressed(evt);
            }
        });

        jb_load_st.setForeground(new java.awt.Color(255, 255, 255));
        jb_load_st.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/carica.png"))); // NOI18N
        jb_load_st.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jb_load_st.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jb_load_st.setMaximumSize(new java.awt.Dimension(52, 52));
        jb_load_st.setMinimumSize(new java.awt.Dimension(52, 52));
        jb_load_st.setPreferredSize(new java.awt.Dimension(30, 30));
        jb_load_st.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_load_stMousePressed(evt);
            }
        });

        javax.swing.GroupLayout jp_tecnicaLayout = new javax.swing.GroupLayout(jp_tecnica);
        jp_tecnica.setLayout(jp_tecnicaLayout);
        jp_tecnicaLayout.setHorizontalGroup(
            jp_tecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_tecnicaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jb_view_st, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jb_load_st, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jp_tecnicaLayout.setVerticalGroup(
            jp_tecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jp_tecnicaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jp_tecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jb_load_st, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jb_view_st, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jt_search.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_search.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Codice", "Nome", "Fornitore"
            }
        )
        {
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        }
    );
    jt_search.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_search.setRowHeight(25);
    jt_search.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mousePressed(java.awt.event.MouseEvent evt) {
            jt_searchMousePressed(evt);
        }
    });
    jScrollPane1.setViewportView(jt_search);

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addComponent(jb_print_etichetta3, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jb_print_etichetta4, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 20, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jp_sicurezza, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jp_tecnica, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addContainerGap())))
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jScrollPane1)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, 628, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcb_uso)))
                    .addContainerGap())))
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel1)
                .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jcb_uso))
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                .addGroup(layout.createSequentialGroup()
                    .addGap(8, 8, 8)
                    .addComponent(jp_sicurezza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addComponent(jp_tecnica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jb_print_etichetta3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jb_print_etichetta4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGap(18, 18, 18)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jtf_nomeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_nomeKeyReleased
	int key = evt.getKeyCode();

	ricercaColorante(jtf_nome.getText().toUpperCase());

	clear();
    }//GEN-LAST:event_jtf_nomeKeyReleased

    private void clear()
    {
	jta_ctw.setText("");
	jl_tipo.setText("Tipologia:");
	jl_prezzo.setText("Prezzo:");
	jl_v_msds.setText("Scheda di sicurezza:");
	jl_codice.setText("Codice:");
	jl_nome.setText("Nome:");
	jl_fornitore.setText("Fornitore:");
	jl_scorta_minima.setText("Quantità ordine (Kg):");
	jp_sicurezza.setVisible(false);
	jp_tecnica.setVisible(false);
    }

    private void jl_prezzoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jl_prezzoMousePressed
	if (enable == null)
	    return;
	
	if (jt_search.getSelectedRow() < 0)
	    return;

	String codice = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
	String fornitore = jl_fornitore.getText().replace("Fornitore: ", "").trim();
	PrezzoProdotti pp = new PrezzoProdotti(this, true, codice, fornitore);
	
	selColorante();
    }//GEN-LAST:event_jl_prezzoMousePressed

    private void jb_print_etichettaMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichettaMousePressed
	if (!jb_print_etichetta.isEnabled())
	    return;

	if (jt_search.getSelectedRow() < 0)
	    return;
	
	String s_codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
        String s_nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
        String s_codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(s_nome_fornitore).getCodice();
	
        print_etichetta p = new print_etichetta(s_codice_prodotto, s_codice_fornitore, "Cisterna");
    }//GEN-LAST:event_jb_print_etichettaMousePressed

    private void jb_print_etichetta2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichetta2MousePressed
	if (!jb_print_etichetta2.isEnabled())
	    return;

	if (jt_search.getSelectedRow() < 0)
	    return;
	
	String s_codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
        String s_nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
        String s_codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(s_nome_fornitore).getCodice();
	
        print_etichetta p = new print_etichetta(s_codice_prodotto, s_codice_fornitore, "Manuale");
    }//GEN-LAST:event_jb_print_etichetta2MousePressed

    private void jb_print_etichetta3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichetta3MousePressed
	ShowNormativaProdotto show = new ShowNormativaProdotto(s_codice,
        FornitoreSing.getInstance().getFornitoreByNome(s_fornitore).getCodice());
    }//GEN-LAST:event_jb_print_etichetta3MousePressed

    private void jcb_usoStateChanged(javax.swing.event.ChangeEvent evt)//GEN-FIRST:event_jcb_usoStateChanged
    {//GEN-HEADEREND:event_jcb_usoStateChanged
	ricercaColorante(jtf_nome.getText().toUpperCase());
    }//GEN-LAST:event_jcb_usoStateChanged

    private void jb_print_etichetta_coloranrteMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichetta_coloranrteMousePressed
	if (jb_print_etichetta_coloranrte.isEnabled() && s_codice.length() > 0)
	{
	    String lotto = sceltaLotto();

	    if (lotto != null)
	    {
		String id = generaSeriale(lotto);
		TreeMap<String, String> tm_colorante = new TreeMap<>();
		tm_colorante.put("codice", s_codice);
		tm_colorante.put("nome", s_colorante);
		tm_colorante.put("fornitore", s_fornitore);
		tm_colorante.put("classe", s_classe);
		tm_colorante.put("lotto", lotto);
		tm_colorante.put("barcode", id);

		CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_colorante);
		PrintEtichetta pe = new PrintEtichetta();
		System.out.println(cp.getPathEtichetta());
		pe.setPrinter(MachineConfig.getInstanceData().
			getValoreByParametro("nome stampante etichette"));
		pe.setPath(cp.getPathEtichetta());
		pe.run();
	    }
	}
    }//GEN-LAST:event_jb_print_etichetta_coloranrteMousePressed

    private void jb_print_etichetta_coloranrte1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichetta_coloranrte1MousePressed
	if (jb_print_etichetta_coloranrte1.isEnabled() && s_codice.length() > 0)
	{
	    String lotto = sceltaLotto();

	    if (lotto != null)
	    {
		TreeMap<String, String> tm_colorante = new TreeMap<>();
		tm_colorante.put("codice", s_codice);
		tm_colorante.put("nome", s_colorante);
		tm_colorante.put("fornitore", s_fornitore);
		tm_colorante.put("classe", s_classe);
		tm_colorante.put("lotto", lotto);

		CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_colorante);
		PrintEtichetta pe = new PrintEtichetta();
		pe.setPrinter(MachineConfig.getInstanceData().
			getValoreByParametro("nome stampante etichette"));
		pe.setPath(cp.getPathEtichetta());
		pe.run();
	    }
	}
    }//GEN-LAST:event_jb_print_etichetta_coloranrte1MousePressed

    private void jl_scorta_minimaMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jl_scorta_minimaMousePressed
	if (enable == null)
	    return;

	int i_qta = 0;
	String s_qta = JOptionPane.showInputDialog("Inserisci la quantità dell'ordine (Kg):");

	if ((s_qta != null) && (s_qta.length() > 0))
	{
	    try
	    {
		i_qta = Integer.parseInt(s_qta);

		try
		{
		    ConnessionePG conPG = new ConnessionePG(dbTifas);
		    String s_codice = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();

		    String sql = "UPDATE archivio_prodotti "
			    + " SET qta_ordine_std = " + i_qta
			    + " WHERE codice = '" + s_codice + "'";

		    conPG.update(sql);
		    conPG.close();

		    selColorante();
		}
		catch (SQLException ex)
		{
		    Logger.getLogger(jf_listino.class.getName()).log(Level.SEVERE, null, ex);
		}
	    }
	    catch (java.lang.NumberFormatException ex)
	    {
		JOptionPane.showMessageDialog(this,
			"Il valore usato per impostare la quantità dell'ordine non è valido.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    }
	}
    }//GEN-LAST:event_jl_scorta_minimaMousePressed

    private void jl_v_msdsMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jl_v_msdsMousePressed
    {//GEN-HEADEREND:event_jl_v_msdsMousePressed
	if (enable == null)
	    return;

	if (jt_search.getSelectedRow() < 0)
	    return;
	
	String s_codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
        String s_nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
        
        String s_codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(s_nome_fornitore).getCodice();
        
	MSDS_SetDati msds = new MSDS_SetDati(this, true, s_codice_prodotto, s_codice_fornitore);

	selColorante();
    }//GEN-LAST:event_jl_v_msdsMousePressed

    private void jb_print_etichetta4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_print_etichetta4MousePressed
	String codice_prodotto = jl_codice.getText().replace("Codice:", "").trim();
        String codice_fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
	FR_Show fr = new FR_Show(codice_prodotto, codice_fornitore);
	fr.run();
    }//GEN-LAST:event_jb_print_etichetta4MousePressed

    private void jb_view_sdsMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_view_sdsMousePressed
    {//GEN-HEADEREND:event_jb_view_sdsMousePressed
	openScheda(true);
    }//GEN-LAST:event_jb_view_sdsMousePressed

    private void jb_load_sdsMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_load_sdsMousePressed
    {//GEN-HEADEREND:event_jb_load_sdsMousePressed
	if (!jb_load_sds.isEnabled())
	    return;

	JFileChooser jfc = setFileChooser();
	int result = jfc.showOpenDialog(this);

	if (result == JFileChooser.APPROVE_OPTION)
	{
	    File sel_file = jfc.getSelectedFile();

	    if (!sel_file.getName().endsWith(".pdf"))
	    {
		JOptionPane.showMessageDialog(this,
			"Il file deve essere necessariamente un documento PDF",
			"Tipo file errato",
			JOptionPane.WARNING_MESSAGE);
	    }
	    else
	    {
		String codice = jl_codice.getText().replace("Codice:", "").trim();

		if (isSchedaPresente(true))
		{
		    moveSchedaOld(true);

		    String azione = "Scheda di sicurezza vecchia del prodotto " + codice + " spostata nella cartella old";

		    inserisciLog(azione);
		}

		if (copyFile(sel_file, true))
		{
		    JOptionPane.showMessageDialog(this,
			    "Scheda di sicurezza caricata correttamente",
			    "",
			    JOptionPane.INFORMATION_MESSAGE);

		    String azione = "Scheda di sicurezza del prodotto " + codice + " caricata";

		    inserisciLog(azione);
		}
		else
		{
		    JOptionPane.showMessageDialog(this,
			    "Errore durante il caricamento della scheda di sicurezza",
			    "Attenzione",
			    JOptionPane.WARNING_MESSAGE);
		}
	    }
	}
    }//GEN-LAST:event_jb_load_sdsMousePressed

    private void jb_view_stMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_view_stMousePressed
    {//GEN-HEADEREND:event_jb_view_stMousePressed
	openScheda(false);
    }//GEN-LAST:event_jb_view_stMousePressed

    private void jb_load_stMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_load_stMousePressed
    {//GEN-HEADEREND:event_jb_load_stMousePressed
	if (!jb_load_st.isEnabled())
	    return;

	JFileChooser jfc = setFileChooser();
	int result = jfc.showOpenDialog(this);

	if (result == JFileChooser.APPROVE_OPTION)
	{
	    File sel_file = jfc.getSelectedFile();

	    if (!sel_file.getName().endsWith(".pdf"))
	    {
		JOptionPane.showMessageDialog(this,
			"Il file deve essere necessariamente un documento PDF",
			"Tipo file errato",
			JOptionPane.WARNING_MESSAGE);
	    }
	    else
	    {
		String codice = jl_codice.getText().replace("Codice:", "").trim();

		if (isSchedaPresente(false))
		{
		    moveSchedaOld(false);

		    String azione = "Scheda tecnica vecchia del prodotto " + codice + " spostata nella cartella old";

		    inserisciLog(azione);
		}

		if (copyFile(sel_file, false))
		{
		    JOptionPane.showMessageDialog(this,
			    "Scheda tecnica caricata correttamente",
			    "",
			    JOptionPane.INFORMATION_MESSAGE);

		    String azione = "Scheda tecnica del prodotto " + codice + " caricata";

		    inserisciLog(azione);
		}
		else
		{
		    JOptionPane.showMessageDialog(this,
			    "Errore durante il caricamento della scheda tecnicaa",
			    "Attenzione",
			    JOptionPane.WARNING_MESSAGE);
		}
	    }
	}
    }//GEN-LAST:event_jb_load_stMousePressed

    private void jt_searchMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jt_searchMousePressed
    {//GEN-HEADEREND:event_jt_searchMousePressed
        clear();
	selColorante();
    }//GEN-LAST:event_jt_searchMousePressed

    private void inserisciLog(String azione)
    {
	String utente = met.getNomePC();
	ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
	TreeMap<String, String> tm_row = new TreeMap<>();

	tm_row.put("utente", utente);
	tm_row.put("azione", azione);

	al_row.add(tm_row);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);

	    con.insertAl(al_row, "log_cc");
	    con.close();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private boolean copyFile(File f, boolean sicurezza)
    {
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
	File f_dest = null;
	File f_fornitore_folder = null;

	if (sicurezza)
	{
	    f_dest = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
	    f_fornitore_folder = new File(path_sicurezza + fornitore);
	}
	else
	{
	    f_dest = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
	    f_fornitore_folder = new File(path_tecnica + fornitore);
	}

	try
	{
	    if (!f_fornitore_folder.exists())
		if (!f_fornitore_folder.mkdir())
		    return false;

	    Files.copy(f.toPath(), f_dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
	}
	catch (IOException ex)
	{
	    System.err.println(ex.getMessage());
	    return false;
	}

	return true;
    }

    private void moveSchedaOld(boolean sicurezza)
    {
	File f_scheda = null;
	File f_old_folder = null;
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();

	if (sicurezza)
	{
	    f_scheda = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
	    f_old_folder = new File(path_sicurezza + fornitore + "\\old\\");
	}
	else
	{
	    f_scheda = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");
	    f_old_folder = new File(path_tecnica + fornitore + "\\old\\");
	}

	if (!f_old_folder.exists())
	    f_old_folder.mkdir();

	try
	{
	    BasicFileAttributes bfa = Files.readAttributes(f_scheda.toPath(), BasicFileAttributes.class);
	    FileTime creation_time = bfa.lastModifiedTime();
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    String s_creation_time = sdf.format(creation_time.toMillis());
	    String s_new_path = f_old_folder.getAbsolutePath() + "\\" + prodotto + "_" + s_creation_time + ".pdf";
	    File f_new_scheda = new File(s_new_path);

	    Files.move(f_scheda.toPath(), f_new_scheda.toPath(), StandardCopyOption.REPLACE_EXISTING);
	}
	catch (IOException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private boolean isSchedaPresente(boolean sicurezza)
    {
	File f = null;
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();

	if (sicurezza)
	    f = new File(path_sicurezza + fornitore + "\\" + prodotto + ".pdf");
	else
	    f = new File(path_tecnica + fornitore + "\\" + prodotto + ".pdf");

	return f.exists();
    }

    private JFileChooser setFileChooser()
    {
	JFileChooser jfc = new JFileChooser(System.getProperty("user.home") + "\\Desktop");
	FileFilter pdfFilter = new FileTypeFilter(".pdf", "Documenti PDF");

	jfc.addChoosableFileFilter(pdfFilter);
	jfc.setFileSelectionMode(JFileChooser.FILES_ONLY);
	jfc.setAcceptAllFileFilterUsed(true);

	return jfc;
    }

    private void openScheda(boolean sicurezza)
    {
	String prodotto = jl_nome.getText().replace("Nome:", "").trim();
	String fornitore = jl_fornitore.getText().replace("Fornitore:", "").trim();
	String s_path_sic = path_sicurezza + fornitore + "\\" + prodotto + ".pdf";
	String s_path_tec = path_tecnica + fornitore + "\\" + prodotto + ".pdf";

	File f_sds = new File(s_path_sic);
	File f_st = new File(s_path_tec);

	if (sicurezza)
	{
	    if (f_sds.exists())
		new OpenDocument(f_sds);
	    else
		JOptionPane.showMessageDialog(this,
			"La scheda di sicurezza per il prodotto selezionato non è stata trovata",
			"Scheda non trovata",
			JOptionPane.WARNING_MESSAGE);
	}
	else
	{
	    if (f_st.exists())
		new OpenDocument(f_st);
	    else
		JOptionPane.showMessageDialog(this,
			"La scheda tecnica per il prodotto selezionato non è stata trovata",
			"Scheda non trovata",
			JOptionPane.WARNING_MESSAGE);
	}
    }

    private String sceltaLotto()
    {
	ArrayList<String> al_lotti = new ArrayList<>();
	al_lotti.add("");
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);

	    Vector v_par = new Vector();
	    v_par.add("lotto");

	    String sql_magazzino = "SELECT DISTINCT lotto "
		    + " FROM prodotti_magazzino"
		    + " WHERE codice_prodotto = '" + s_codice + "' ";
	    Vector v_res_1 = con.getResult(sql_magazzino, v_par);

	    String sql_uso = " SELECT lotto "
		    + " FROM prodotti_uso_cc "
		    + " WHERE id_prodotto = '" + s_codice + "' "
		    + " ORDER BY data_inserimento DESC";

	    Vector v_res_2 = con.getResult(sql_uso, v_par);

	    con.close();
	    if (v_res_1.size() == 0 && v_res_2.size() == 0)
	    {
		JOptionPane.showMessageDialog(this,
			"Non sono presenti lotti di questo prodotto in magazzino.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
		return null;
	    }
	    else
	    {
		for (int i = 0; i < v_res_1.size(); i++)
		{
		    Hashtable ht = (Hashtable) v_res_1.get(i);
		    al_lotti.add((String) ht.get("lotto"));
		}
		if (v_res_2.size() > 0)
		{
		    Hashtable ht = (Hashtable) v_res_2.get(0);
		    if (al_lotti.contains((String) ht.get("lotto")) == false)
		    {
			al_lotti.add((String) ht.get("lotto"));
		    }
		}
	    }

	}
	catch (SQLException e)
	{
	    return null;
	}

	if (al_lotti.size() > 2)
	{
	    Object[] possibilities = al_lotti.toArray(new String[al_lotti.size()]);
	    String s = (String) JOptionPane.showInputDialog(
		    this,
		    "Selezionare il numero del lotto",
		    "Lotto",
		    JOptionPane.PLAIN_MESSAGE,
		    null,
		    possibilities, null);

	    if ((s != null) && (s.length() > 0))
	    {
		return s;
	    }
	    return null;
	}
	else if (al_lotti.size() == 2)
	{
	    al_lotti.remove("");
	    return al_lotti.get(0);
	}
	else
	{
	    return null;
	}
    }

    private String generaSeriale(String lotto)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);

	        String insert = "INSERT INTO prodotti_prelievi "
		    + " (id_prodotto, lotto, codice_fornitore) "
		    + " VALUES ('" + s_codice + "',"
		    + "'" + lotto + "', "
		    + "'" + FornitoreSing.getInstance().getFornitoreByNome(s_fornitore).getCodice() + "')";

	    con.update(insert);

	    String select_oid = "SELECT currval('prodotti_prelievi_oid_seq')";
	    Vector v_par = new Vector();
	    v_par.add("id");
	    Vector v_res_id = con.getResult(select_oid, v_par);

	    Hashtable ht_id = (Hashtable) v_res_id.get(0);
	    String id = (String) ht_id.get("id");
	    con.close();

	    return id;
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(jf_listino.class.getName()).log(Level.SEVERE, null, ex);
	    return null;
	}
    }

    public void selColorante()
    {
	if (jt_search.getSelectedRow() < 0)
	    return;
	
	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    s_codice = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
            s_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();

	    String s_sql = "SELECT ap.nome, f.nome, ap.tipo, ap.classe, pz.data,"
		    + " pz.prezzo,ap.color_index, ap.note, ap.note_l,"
		    + " ap.qta_ordine_std, ap2f.msds_versione, ap2f.msds_data "
		    + " FROM archivio_prodotti ap INNER JOIN archivio_prodotti2fornitore ap2f "
                    + " ON ap.codice = ap2f.codice_prodotto "
                    + " INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "
                    + " LEFT JOIN archivio_prezzi pz "
		    + " ON ap2f.codice_prodotto = pz.codice AND ap2f.codice_fornitore = pz.codice_fornitore  "
                    + " WHERE ap.codice = '" + s_codice + "' "
                    + " AND f.nome = '" + s_fornitore + "' "
		    + " ORDER BY pz.data DESC LIMIT 1";

	    String s_sql_compl = "SELECT c.metallo, c.qta, c.note"
		    + " FROM archivio_prodotti a, prodotti_comp c"
		    + " WHERE c.id_prodotto = a.codice and c.id_prodotto = '"
		    + s_codice + "'";
	    Vector v_par_compl = new Vector();
	    v_par_compl.add("metallo");
	    v_par_compl.add("qta");
	    v_par_compl.add("note");

	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("tipo");
	    v_par.add("classe");
	    v_par.add("prezzo_data");
	    v_par.add("prezzo");
	    v_par.add("ci");
	    v_par.add("ctw_note");
	    v_par.add("ctw_note_l");
	    v_par.add("qta_ordine_std");
	    v_par.add("msds_versione");
	    v_par.add("msds_data");

	    Vector v_res = conPG.getResult(s_sql, v_par);

	    Vector v_res_comp = conPG.getResult(s_sql_compl, v_par_compl);

	    conPG.close();

	    System.out.println(v_res.size() + " " + s_sql);
	    System.out.println(v_res_comp.size() + " " + s_sql_compl);

	    try
	    {
		Hashtable ht = (Hashtable) v_res.get(0);

		String s_prezzo = (String) ht.get("prezzo");

		Double d_prezzo = 0.0;
		try
		{
		    d_prezzo = Double.parseDouble(s_prezzo);
		}
		catch (NullPointerException e)
		{
		}
		catch (NumberFormatException e)
		{
		}

		if (d_prezzo > 0)
		{
		    jl_prezzo.setText("Prezzo: " + d_prezzo + " €"
			    + " (" + met.dataENGtoITA((String) ht.get("prezzo_data")) + ")");
		}
		else
		{
		    jl_prezzo.setText("Prezzo: n.d.");
		}

		s_classe = ((String) ht.get("classe"));
		s_colorante = ((String) ht.get("nome"));
		if (ht.get("qta_ordine_std") != null)
		{
		    i_scorta_minima = Integer.parseInt((String) ht.get("qta_ordine_std"));
		}

		jl_nome.setText("Nome: " + s_colorante);
		jl_codice.setText("Codice: " + s_codice);
		jl_fornitore.setText("Fornitore: " + ((String) ht.get("fornitore")));
		s_fornitore = (String) ht.get("fornitore");
		jl_scorta_minima.setText("Quantità ordine (Kg): " + i_scorta_minima);

		jl_tipo.setText("Tipo: " + ((String) ht.get("tipo"))
			+ " (" + ((String) ht.get("classe")) + ")");

		String msds_testo = "";

		if (ht.get("msds_data") != null)
		{
		    msds_testo = (String) ht.get("msds_data");
		    msds_testo = met.dataENGtoITA(msds_testo);

		    if (ht.get("msds_versione") != null)
		    {
			msds_testo += " - Ver. " + ht.get("msds_versione");
		    }

		    jl_v_msds.setText("Scheda di sicurezza: " + msds_testo);
		}
		
		// ctw
		String s_metallo = "";

		try
		{
		    Hashtable ht_comp = (Hashtable) v_res_comp.get(0);
		    if (((String) ht_comp.get("metallo")) != null)
		    {
			double d_perc = 0.0;
			try
			{
			    d_perc = Double.parseDouble((String) ht_comp.get("qta"));
			    d_perc = met.approssimaDouble(d_perc, 2);
			    System.out.println("pres metallo");
			}
			catch (java.lang.NumberFormatException e)
			{
			}

			System.out.println("---" + ht_comp.get("metallo"));
			if (ht_comp.get("metallo") != null)
			{
			    s_metallo = ((String) ht_comp.get("metallo") + " "
				    + d_perc + "%");
			}
			if (ht_comp.get("note") != null && !((String) ht_comp.get("note")).equals(""))
			{
			    s_metallo = s_metallo + " (" + (String) ht_comp.get("note") + ")";
			}
		    }
		}
		catch (java.lang.ArrayIndexOutOfBoundsException e)
		{
		}

		String s_ctw = "";

		if (((String) ht.get("ctw_note")) != null)
		{
		    s_ctw = ((String) ht.get("ctw_note"));
		}

		if (((String) ht.get("ctw_note_l")) != null)
		{
		    if (s_ctw.length() == 0)
		    {
			s_ctw = ((String) ht.get("ctw_note_l"));
		    }
		    else
		    {
			s_ctw = s_ctw + "\n"
				+ ((String) ht.get("ctw_note_l"));
		    }

		}

		String s_tot = "";

		if (!s_metallo.equals(""))
		{
		    s_tot = s_metallo + "\n";
		}
		if (((String) ht.get("ctw_note_l")) != null)
		{
		    s_tot = s_tot + ((String) ht.get("ctw_note_l")) + "\n";
		}

		if (((String) ht.get("ctw_note")) != null)
		{
		    s_tot = s_tot + ((String) ht.get("ctw_note")) + "\n";
		}

		jta_ctw.setText(s_tot);

		jp_sicurezza.setVisible(true);

		if (!((String) ht.get("tipo")).equals("colorante"))
		{
		    jp_tecnica.setVisible(true);
		}
	    }
	    catch (java.lang.ArrayIndexOutOfBoundsException e)
	    {
		JOptionPane.showMessageDialog(null,
			"Le informazioni non sono disponibili",
			"Attenzione",
			JOptionPane.ERROR_MESSAGE);
	    }

	}
	catch (SQLException ex)
	{
	    Logger.getLogger(jf_listino.class.getName()).log(Level.SEVERE, null, ex);
	}
    }

    private void removeAllTableRows()
    {
	DefaultTableModel dm = (DefaultTableModel)jt_search.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);
    }
    
    public void ricercaColorante(String s)
    {
	if (s.length() > 0)
	{
	    removeAllTableRows();
	    
	    Vector v_res = lp.getProdottiRicerca(s, jcb_uso.isSelected());
	    DefaultTableModel dtm = (DefaultTableModel)jt_search.getModel();

	    if (v_res.size() >= 0)
	    {
		for (int i = 0; i < v_res.size(); i++)
		{
		    Prodotto p = (Prodotto) v_res.get(i);
		    Vector v_row = new Vector();

		    v_row.add(p.getCodice());
		    v_row.add(p.getNome());
		    v_row.add(p.getFornitore());
		    
		    dtm.addRow(v_row);
		}
	    }
	    else
	    {
		JOptionPane.showMessageDialog(null,
			"Nessun colorante trovato.",
			"Attenzione",
			JOptionPane.WARNING_MESSAGE);
	    }
	}
    }

    private Metodi met = new Metodi();
    private MetodiAS metAS = new MetodiAS();

    private String s_codice = "";
    private String s_fornitore = "";
    private String s_colorante = "";
    private String s_classe = "";
    private int i_scorta_minima = 0;

    private String s_livello_accesso = "";
    private ListaProdotti lp = ListaProdotti.getIstance();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String path_sicurezza = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE DI SICUREZZA\\";
    private String path_tecnica = "\\\\TIFAS-NAS-1\\Schede\\SCHEDE TECNICHE\\";
    private String enable = null;
    private MachineConfig mc = MachineConfig.getInstanceData();

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton jb_load_sds;
    private javax.swing.JButton jb_load_st;
    private javax.swing.JButton jb_print_etichetta;
    private javax.swing.JButton jb_print_etichetta2;
    private javax.swing.JButton jb_print_etichetta3;
    private javax.swing.JButton jb_print_etichetta4;
    private javax.swing.JButton jb_print_etichetta_coloranrte;
    private javax.swing.JButton jb_print_etichetta_coloranrte1;
    private javax.swing.JButton jb_view_sds;
    private javax.swing.JButton jb_view_st;
    private javax.swing.JCheckBox jcb_uso;
    private javax.swing.JLabel jl_codice;
    private javax.swing.JLabel jl_fornitore;
    private javax.swing.JLabel jl_nome;
    private javax.swing.JLabel jl_prezzo;
    private javax.swing.JLabel jl_scorta_minima;
    private javax.swing.JLabel jl_tipo;
    private javax.swing.JLabel jl_v_msds;
    private javax.swing.JPanel jp_sicurezza;
    private javax.swing.JPanel jp_tecnica;
    private javax.swing.JTable jt_search;
    private javax.swing.JTextArea jta_ctw;
    private javax.swing.JTextField jtf_nome;
    // End of variables declaration//GEN-END:variables
}