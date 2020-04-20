package cucinacolorigestione;

import fornitore.FornitoreSing;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class cucina_colori extends javax.swing.JFrame
{
    public cucina_colori()
    {
	initComponents();

	run();
	setDimensioneColonne();
	
	jbFineLottoCisterna.setOpaque(false);
	jbFineLottoCisterna.setContentAreaFilled(false);
	jbFineLottoManuale.setOpaque(false);
	jbFineLottoManuale.setContentAreaFilled(false);
	jbFineLottoSilos.setOpaque(false);
	jbFineLottoSilos.setContentAreaFilled(false);

	met.centerFrame(this);
	this.setVisible(true);
    }
    
    private void setDimensioneColonne()
    {
	int i_dim_codice = 120;
	int i_dim_nome = 470;
	int i_dim_fornitore = 320;
	
	met.setLarghezzaColonna(jt_search, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_search, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_search, i_dim_fornitore, "Fornitore");
	
	ArrayList<Integer> al_center = new ArrayList<>();
	
	al_center.add(0);
	
	met.centerTextInCol(jt_search, al_center);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jtf_nome = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jpSilos = new javax.swing.JPanel();
        jbFineLottoSilos = new javax.swing.JButton();
        jl_macchina = new javax.swing.JLabel();
        jpManuale = new javax.swing.JPanel();
        jl_manuale = new javax.swing.JLabel();
        jbFineLottoManuale = new javax.swing.JButton();
        jpCisterna = new javax.swing.JPanel();
        jbFineLottoCisterna = new javax.swing.JButton();
        jl_cisterna = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jt_search = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(713, 72));

        jtf_nome.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N
        jtf_nome.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyReleased(java.awt.event.KeyEvent evt)
            {
                jtf_nomeKeyReleased(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel1.setText("Nome prodotto");

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setMaximumSize(new java.awt.Dimension(713, 246));
        jPanel1.setMinimumSize(new java.awt.Dimension(713, 246));
        jPanel1.setPreferredSize(new java.awt.Dimension(713, 246));

        jButton1.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton1.setText("jButton1");
        jButton1.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton1.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton1.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton1.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                jButton1MouseClicked(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton3.setText("jButton1");
        jButton3.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton3.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton3.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton3.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton3MousePressed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton2.setText("jButton1");
        jButton2.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton2.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton2.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton2.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton2MousePressed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton4.setText("jButton1");
        jButton4.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton4.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton4.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton4.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton4MousePressed(evt);
            }
        });

        jButton5.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton5.setText("jButton1");
        jButton5.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton5.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton5.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton5.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton5MousePressed(evt);
            }
        });

        jButton6.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton6.setText("jButton1");
        jButton6.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton6.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton6.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton6.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton6MousePressed(evt);
            }
        });

        jButton8.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton8.setText("jButton1");
        jButton8.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton8.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton8.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton8.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton8MousePressed(evt);
            }
        });

        jButton7.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jButton7.setText("jButton1");
        jButton7.setMaximumSize(new java.awt.Dimension(450, 35));
        jButton7.setMinimumSize(new java.awt.Dimension(450, 35));
        jButton7.setPreferredSize(new java.awt.Dimension(450, 35));
        jButton7.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton7MousePressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, 451, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jpSilos.setMaximumSize(new java.awt.Dimension(713, 72));
        jpSilos.setMinimumSize(new java.awt.Dimension(713, 72));
        jpSilos.setPreferredSize(new java.awt.Dimension(713, 72));

        jbFineLottoSilos.setForeground(new java.awt.Color(255, 255, 255));
        jbFineLottoSilos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/empty_box.png"))); // NOI18N
        jbFineLottoSilos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbFineLottoSilos.setMaximumSize(new java.awt.Dimension(50, 50));
        jbFineLottoSilos.setMinimumSize(new java.awt.Dimension(50, 50));
        jbFineLottoSilos.setPreferredSize(new java.awt.Dimension(50, 50));
        jbFineLottoSilos.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jbFineLottoSilosMousePressed(evt);
            }
        });

        jl_macchina.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_macchina.setText("Lotto attuale silos");

        javax.swing.GroupLayout jpSilosLayout = new javax.swing.GroupLayout(jpSilos);
        jpSilos.setLayout(jpSilosLayout);
        jpSilosLayout.setHorizontalGroup(
            jpSilosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpSilosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jbFineLottoSilos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jl_macchina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jpSilosLayout.setVerticalGroup(
            jpSilosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jpSilosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jbFineLottoSilos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(jpSilosLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jl_macchina)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jpManuale.setMaximumSize(new java.awt.Dimension(713, 72));
        jpManuale.setMinimumSize(new java.awt.Dimension(713, 72));
        jpManuale.setPreferredSize(new java.awt.Dimension(713, 72));

        jl_manuale.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_manuale.setText("Lotto attuale manuale");

        jbFineLottoManuale.setForeground(new java.awt.Color(255, 255, 255));
        jbFineLottoManuale.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/empty_box.png"))); // NOI18N
        jbFineLottoManuale.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbFineLottoManuale.setMaximumSize(new java.awt.Dimension(50, 50));
        jbFineLottoManuale.setMinimumSize(new java.awt.Dimension(50, 50));
        jbFineLottoManuale.setPreferredSize(new java.awt.Dimension(50, 50));
        jbFineLottoManuale.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jbFineLottoManualeMousePressed(evt);
            }
        });

        javax.swing.GroupLayout jpManualeLayout = new javax.swing.GroupLayout(jpManuale);
        jpManuale.setLayout(jpManualeLayout);
        jpManualeLayout.setHorizontalGroup(
            jpManualeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jpManualeLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jbFineLottoManuale, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jl_manuale, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jpManualeLayout.setVerticalGroup(
            jpManualeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpManualeLayout.createSequentialGroup()
                .addGroup(jpManualeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpManualeLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jbFineLottoManuale, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpManualeLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(jl_manuale)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jpCisterna.setMaximumSize(new java.awt.Dimension(713, 72));
        jpCisterna.setMinimumSize(new java.awt.Dimension(713, 72));
        jpCisterna.setPreferredSize(new java.awt.Dimension(713, 72));

        jbFineLottoCisterna.setForeground(new java.awt.Color(255, 255, 255));
        jbFineLottoCisterna.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/empty_box.png"))); // NOI18N
        jbFineLottoCisterna.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbFineLottoCisterna.setMaximumSize(new java.awt.Dimension(50, 50));
        jbFineLottoCisterna.setMinimumSize(new java.awt.Dimension(50, 50));
        jbFineLottoCisterna.setPreferredSize(new java.awt.Dimension(50, 50));
        jbFineLottoCisterna.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jbFineLottoCisternaMousePressed(evt);
            }
        });

        jl_cisterna.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jl_cisterna.setText("Lotto attuale cisterna");

        javax.swing.GroupLayout jpCisternaLayout = new javax.swing.GroupLayout(jpCisterna);
        jpCisterna.setLayout(jpCisternaLayout);
        jpCisternaLayout.setHorizontalGroup(
            jpCisternaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpCisternaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jbFineLottoCisterna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jl_cisterna, javax.swing.GroupLayout.DEFAULT_SIZE, 625, Short.MAX_VALUE)
                .addContainerGap())
        );
        jpCisternaLayout.setVerticalGroup(
            jpCisternaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpCisternaLayout.createSequentialGroup()
                .addGroup(jpCisternaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpCisternaLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jbFineLottoCisterna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jpCisternaLayout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jl_cisterna)))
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
    jt_search.addMouseListener(new java.awt.event.MouseAdapter()
    {
        public void mousePressed(java.awt.event.MouseEvent evt)
        {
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
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jtf_nome))
                .addComponent(jpSilos, javax.swing.GroupLayout.DEFAULT_SIZE, 931, Short.MAX_VALUE)
                .addComponent(jpManuale, javax.swing.GroupLayout.DEFAULT_SIZE, 931, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 931, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jpCisterna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addComponent(jScrollPane1))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addGap(20, 20, 20)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel1)
                .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jpSilos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(jpManuale, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addComponent(jpCisterna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jtf_nomeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jtf_nomeKeyReleased
	if (!jtf_nome.getText().equals(""))
	    ricercaColorante(jtf_nome.getText().toUpperCase());
    }//GEN-LAST:event_jtf_nomeKeyReleased

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
	JButton jb_temp = (JButton) v_button.get(0);
	
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton1MouseClicked

    private void getLottiAttuali()
    {
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("lotto");
	    v_par.add("data ins");

	    String codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
            String nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
            String codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(nome_fornitore).getCodice();
	    my.metodi.ConnessionePG conPG = new my.metodi.ConnessionePG(dbTifas);
	    
	    String s_man = "";
	    
	    if (lp.isEliminatoLottoManuale(codice_prodotto) == false)
	    {

		String s_sql_man = "SELECT lotto, data_inserimento "
			+ " FROM prodotti_uso_cc   "
			+ " WHERE collocazione = 'Manuale' and id_prodotto = '" + codice_prodotto + "' "
                        + " AND codice_fornitore = '" + codice_fornitore + "' "
			+ " AND data_fine IS NULL"
			+ " ORDER BY data_inserimento DESC";
		System.out.println(s_sql_man);

		Vector v_res_man = conPG.getResult(s_sql_man, v_par);

		try
		{
		    Hashtable ht = (Hashtable) v_res_man.get(0);

		    s_man = "Lotto attuale manuale: " + (String) ht.get("lotto")
			    + " - " + (String) ht.get("data ins");
		    jpManuale.setVisible(true);
		}
		catch (java.lang.ArrayIndexOutOfBoundsException ex)
		{
		    s_man = "Lotto attuale manuale: n.d.";
		    jpManuale.setVisible(false);
		}

	    }
	    else
	    {
		s_man = "Lotto attuale manuale: n.d.";
	    }
	    jl_manuale.setText(s_man);

	    String s_sql_mac = "SELECT lotto, data_inserimento "
		    + " from prodotti_uso_cc   "
		    + " where collocazione = 'Silos' and id_prodotto = '"
		    + codice_prodotto + "' "
                    + " AND codice_fornitore = '" + codice_fornitore + "' "
		    + " AND data_fine IS NULL"
		    + " ORDER BY data_inserimento DESC";

	    System.out.println(s_sql_mac);
	    Vector v_res_mac = conPG.getResult(s_sql_mac, v_par);

	    String s_mac = "";
	    try
	    {
		Hashtable ht_mac = (Hashtable) v_res_mac.get(0);

		s_mac = "Lotto attuale Silos: " + (String) ht_mac.get("lotto")
			+ " - " + (String) ht_mac.get("data ins");
		jpSilos.setVisible(true);
	    }
	    catch (java.lang.ArrayIndexOutOfBoundsException ex)
	    {
		s_mac = "Lotto attuale Silos: n.d.";
		jpSilos.setVisible(false);
	    }
	    jl_macchina.setText(s_mac);

	    String s_sql_cis = "SELECT lotto, data_inserimento "
		    + " from prodotti_uso_cc   "
		    + " where collocazione = 'Cisterna' and id_prodotto = '"
		    + codice_prodotto + "' "
                    + " AND codice_fornitore = '" + codice_fornitore + "' "
		    + " AND data_fine IS NULL"
		    + " ORDER BY data_inserimento DESC";

	    System.out.println(s_sql_cis);
	    Vector v_res_cis = conPG.getResult(s_sql_cis, v_par);

	    String s_cis = "";
	    try
	    {
		Hashtable ht_cis = (Hashtable) v_res_cis.get(0);

		s_cis = "Lotto attuale cisterna: " + (String) ht_cis.get("lotto")
			+ " - " + (String) ht_cis.get("data ins");

		jpCisterna.setVisible(true);
	    }
	    catch (java.lang.ArrayIndexOutOfBoundsException ex)
	    {
		jpCisterna.setVisible(false);
		s_cis = "Lotto attuale cisterna: n.d.";
	    }
	    jl_cisterna.setText(s_cis);

	    conPG.close();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    System.out.println("SQL");
	}
    }

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
	JButton jb_temp = (JButton) v_button.get(1);
	System.out.println(jb_temp.getText());
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton2MousePressed

    private void jButton3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(2);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton3MousePressed

    private void jButton4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton4MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(3);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton4MousePressed

    private void jButton5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton5MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(4);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton5MousePressed

    private void jButton6MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton6MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(5);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton6MousePressed

    private void jButton7MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton7MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(6);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton7MousePressed

    private void jButton8MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton8MousePressed
	// TODO add your handling code here:
	JButton jb_temp = (JButton) v_button.get(7);
	putLotto(jb_temp.getText());
	this.dispose();
    }//GEN-LAST:event_jButton8MousePressed

    private void jbFineLottoSilosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jbFineLottoSilosMousePressed
	// TODO add your handling code here:
	Object[] options =
	{
	    "SI", "NO"
	};
	int n = JOptionPane.showOptionDialog(this,
		"Sei sicuro di dichiarare terminata questo stock del prodotto?",
		"Fine lotto",
		JOptionPane.YES_NO_OPTION,
		JOptionPane.QUESTION_MESSAGE,
		null,
		options,
		options[0]);
	if (n == 0)
	{
	    setDataFineLotto("Silos", true);
	    getLottiAttuali();
	}
    }//GEN-LAST:event_jbFineLottoSilosMousePressed

    private void jbFineLottoManualeMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jbFineLottoManualeMousePressed
	// TODO add your handling code here:
	Object[] options =
	{
	    "SI", "NO"
	};
	int n = JOptionPane.showOptionDialog(this,
		"Sei sicuro di dichiarare terminata questo stock del prodotto?",
		"Fine lotto",
		JOptionPane.YES_NO_OPTION,
		JOptionPane.QUESTION_MESSAGE,
		null,
		options,
		options[0]);
	if (n == 0)
	{
	    setDataFineLotto("Manuale", true);
	    getLottiAttuali();
	}
    }//GEN-LAST:event_jbFineLottoManualeMousePressed

    private void jbFineLottoCisternaMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jbFineLottoCisternaMousePressed
	// TODO add your handling code here:
	Object[] options =
	{
	    "SI", "NO"
	};
	int n = JOptionPane.showOptionDialog(this,
		"Sei sicuro di dichiarare terminata questo stock del prodotto?",
		"Fine lotto",
		JOptionPane.YES_NO_OPTION,
		JOptionPane.QUESTION_MESSAGE,
		null,
		options,
		options[0]);
	if (n == 0)
	{
	    setDataFineLotto("Cisterna", true);
	    getLottiAttuali();
	}
    }//GEN-LAST:event_jbFineLottoCisternaMousePressed

    private void jt_searchMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jt_searchMousePressed
    {//GEN-HEADEREND:event_jt_searchMousePressed
        if (jt_search.getSelectedRow() >= 0)
	{
	    jl_macchina.setText("Lotto attuale Silos");
	    jl_manuale.setText("Lotto attuale manuale");
	    setDisabledButton();
	    getGiacenza();
	    getLottiAttuali();
	}
    }//GEN-LAST:event_jt_searchMousePressed

    private void putLotto(String s_info)
    {
	String tipo = getTipoCollocazioneProdotto(jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString());
	String nome = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString() + " - " + 
		jt_search.getValueAt(jt_search.getSelectedRow(), 1).toString() + " - " +
		jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
        
        String nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
        
	ins_cc i = new ins_cc(this, true, s_info, nome, tipo, nome_fornitore);
    }

    private void setDataFineLotto(String collocazione, boolean first)
    {
	String codice_prodotto = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
	
	try
	{
	    my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
	    String sql = "UPDATE prodotti_uso_cc pcc3 ";

	    if (first)
	    {
		sql += "SET data_fine = now() ";
	    }
	    else
	    {
		sql += "SET data_fine = data_inserimento + INTERVAL '999 milliseconds' ";
	    }

	    sql += "WHERE (pcc3.id_prodotto, pcc3.lotto, pcc3.data_inserimento, pcc3.collocazione) = ("
		    + "SELECT pcc1.id_prodotto, pcc1.lotto, pcc1.data_inserimento, pcc1.collocazione "
		    + "FROM prodotti_uso_cc pcc1 "
		    + "WHERE pcc1.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc1.collocazione = '" + collocazione + "' "
		    + "AND pcc1.data_inserimento = ("
		    + "SELECT MAX(pcc2.data_inserimento) "
		    + "FROM prodotti_uso_cc pcc2 "
		    + "WHERE pcc2.id_prodotto = '" + codice_prodotto + "' "
		    + "AND pcc2.collocazione = '" + collocazione + "' "
		    + ")"
		    + ")";

	    con.update(sql);
	    con.close();

	    Logging.getInstance("cuc_col").addLogString("Il lotto del colorante "
		    + codice_prodotto + " è stato chiuso manualmente");

	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private String getTipoCollocazioneProdotto(String s)
    {
	String codice = s;
	String sql = "SELECT tipo, data_eliminazione_lotto_manuale "
		+ " FROM archivio_prodotti "
		+ " WHERE codice = '" + codice + "'";
	Vector v_par = new Vector();
	v_par.add("tipo");
	v_par.add("data eliminazione");
	
	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(sql, v_par);
	    Hashtable ht = (Hashtable) v_res.get(0);

	    String tipo = (String) ht.get("tipo");
	    String data_eliminazione = (String) ht.get("data eliminazione");
	    System.out.println("data:" + data_eliminazione);
	    if (tipo.equals("colorante"))
	    {
		if (data_eliminazione == null || data_eliminazione.equals(""))
		    return "colorante manuale";
		else
		    return "colorante auto";
	    }
	    else
		return "prodotto";
	}
	catch (SQLException e)
	{
	    return null;
	}
    }

    private void run()
    {
	v_button.add(jButton1);
	v_button.add(jButton2);
	v_button.add(jButton3);
	v_button.add(jButton4);
	v_button.add(jButton5);
	v_button.add(jButton6);
	v_button.add(jButton7);
	v_button.add(jButton8);

	setDisabledButton();
    }

    public void setDisabledButton()
    {
	for (int i = 0; i < v_button.size(); i++)
	{
	    JButton j_temp = (JButton) v_button.get(i);
	    j_temp.setVisible(false);
	}

	jpCisterna.setVisible(false);
	jpManuale.setVisible(false);
	jpSilos.setVisible(false);
    }

    private void getGiacenza()
    {
	try
	{
	    Vector v_par = new Vector();
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("codice");
	    v_par.add("lotto");
	    v_par.add("numero_lotti");
	    v_par.add("peso_lotto");

	    String s_col = jt_search.getValueAt(jt_search.getSelectedRow(), 0).toString();
            String nome_fornitore = jt_search.getValueAt(jt_search.getSelectedRow(), 2).toString();
            String codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(nome_fornitore).getCodice();

	    String s_sql = "SELECT ap.nome, f.nome, ap.codice,pm.lotto,pm.numero_lotti,"
		    + " pm.peso_lotto, ap.data_eliminazione_lotto_manuale "
		    + " FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f,"
		    + " fornitore f, prodotti_magazzino pm  "
		    + " WHERE ap.codice = ap2f.codice_prodotto "
		    + " AND ap2f.codice_fornitore = f.codice "
		    + " AND pm.codice_prodotto = ap.codice "
                    + " AND ap2f.codice_fornitore = pm.codice_fornitore "
                    + " AND ap.codice = '" + s_col + "'" 
                    + " AND ap2f.codice_fornitore = '" + codice_fornitore + "'";

	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_res = conPG.getResult(s_sql, v_par);

	    for (int i = 0; i < v_res.size(); i++)
	    {
		Hashtable ht = (Hashtable) v_res.get(i);
		JButton jb_temp = (JButton) v_button.get(i);
		jb_temp.setVisible(true);

		String s_info = (String) ht.get("lotto") + "  ->    "
			+ (String) ht.get("peso_lotto") + " Kg   x "
			+ (String) ht.get("numero_lotti") + " pz";

		jb_temp.setText(s_info);
	    }

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private void removeAllTableRows()
    {
	DefaultTableModel dm = (DefaultTableModel)jt_search.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);
    }
    
    private void ricercaColorante(String s)
    {
	removeAllTableRows();
	
	Vector v_res = lp.getProdottiRicerca(s, true);
	DefaultTableModel dtm = (DefaultTableModel)jt_search.getModel();
	
	if (v_res.size() >= 0)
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

    private Vector v_button = new Vector();
    private Metodi met = new Metodi();
    private MetodiAS metAS = new MetodiAS();
    private ListaProdotti lp = ListaProdotti.getIstance();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton jbFineLottoCisterna;
    private javax.swing.JButton jbFineLottoManuale;
    private javax.swing.JButton jbFineLottoSilos;
    private javax.swing.JLabel jl_cisterna;
    private javax.swing.JLabel jl_macchina;
    private javax.swing.JLabel jl_manuale;
    private javax.swing.JPanel jpCisterna;
    private javax.swing.JPanel jpManuale;
    private javax.swing.JPanel jpSilos;
    private javax.swing.JTable jt_search;
    private javax.swing.JTextField jtf_nome;
    // End of variables declaration//GEN-END:variables
}