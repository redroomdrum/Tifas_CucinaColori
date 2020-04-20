package cucinacolorigestione;

import export_prodotti.EXP_LottiProdotti;
import export_prodotti.EXP_SceltaExport;
import export_prodotti.EXP_SceltaExportMensile;
import java.io.File;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import my.metodi.*;
import nuovo_prodotto.NuovoProdotto;
import prodotti_giac.GIAC_ShowData;
import prodotti_giac_premio.PPG_ShowDataTable;
import prodotti_giac_premio.PPG_ShowDataTablePremio;
import schede.ViewSchedeInfo;

public class Main extends javax.swing.JFrame
{
    public Main()
    {
	initComponents();
	ordini();
	met.centerFrame(this);
	this.setVisible(true);

	String enable = mc.getValoreByParametro("accesso completo");
	Propriety p = new Propriety();
	
	if (p.getName().equals("cc"))
	{
	    jb_arrivi.setEnabled(false);
	    jb_magazzino.setEnabled(false);
	    jb_ordini.setEnabled(false);
	}
	else if (p.getName().equals("lab"))
	{
	    jb_arrivi.setEnabled(false);
	    jb_magazzino.setEnabled(false);
	    jb_ordini.setEnabled(false);
	    jb_nuovo1.setEnabled(false);
	    jb_cucinacolori.setEnabled(false);
	}
	else if (enable == null)
	{
	    jb_ordini.setEnabled(false);
	    jb_arrivi.setEnabled(false);
	    jb_magazzino.setEnabled(false);
	    jb_nuovo1.setEnabled(false);
	    jb_giacenza2.setEnabled(false);
	    jb_documentazione.setEnabled(false);
	    jb_cucinacolori.setEnabled(false);
	    jb_nuovo2.setEnabled(false);
	    jb_giacenza.setEnabled(false);
	    jb_giacenza1.setEnabled(false);
	    jb_nuovo_prodotto.setEnabled(false);
	}
	
	jb_nuovo_prodotto.setVisible(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jb_ordini = new javax.swing.JButton();
        jb_magazzino = new javax.swing.JButton();
        jb_arrivi = new javax.swing.JButton();
        jb_nuovo1 = new javax.swing.JButton();
        jb_giacenza2 = new javax.swing.JButton();
        jb_documentazione = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jl_ordini = new javax.swing.JList();
        jLabel1 = new javax.swing.JLabel();
        jb_cucinacolori = new javax.swing.JButton();
        jb_gestione = new javax.swing.JButton();
        jb_nuovo2 = new javax.swing.JButton();
        jb_giacenza = new javax.swing.JButton();
        jb_giacenza1 = new javax.swing.JButton();
        jb_nuovo_prodotto = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestione Magazzino Colori v 1.7");
        setMinimumSize(new java.awt.Dimension(800, 600));
        setResizable(false);

        jb_ordini.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_ordini.setText("ORDINI");
        jb_ordini.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_ordini.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_ordini.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_ordini.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_ordiniMousePressed(evt);
            }
        });

        jb_magazzino.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_magazzino.setText("MAGAZZINO");
        jb_magazzino.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_magazzino.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_magazzino.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_magazzino.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_magazzinoMousePressed(evt);
            }
        });

        jb_arrivi.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_arrivi.setText("ARRIVI");
        jb_arrivi.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_arrivi.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_arrivi.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_arrivi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_arriviMousePressed(evt);
            }
        });

        jb_nuovo1.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_nuovo1.setText("PESATURA RICETTA");
        jb_nuovo1.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_nuovo1.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_nuovo1.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_nuovo1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_nuovo1MousePressed(evt);
            }
        });

        jb_giacenza2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_giacenza2.setText("CONTROLLO GIACENZA MENSILE");
        jb_giacenza2.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_giacenza2.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_giacenza2.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_giacenza2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_giacenza2MousePressed(evt);
            }
        });

        jb_documentazione.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_documentazione.setText("CONTROLLO DOCUMENTAZIONE");
        jb_documentazione.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_documentazione.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_documentazione.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_documentazione.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jb_documentazioneMouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_documentazioneMousePressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jb_magazzino, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_arrivi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_ordini, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_nuovo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jb_giacenza2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_documentazione, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jb_ordini, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addComponent(jb_arrivi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addComponent(jb_magazzino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jb_nuovo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jb_giacenza2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jb_documentazione, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jl_ordini.setFont(new java.awt.Font("Monospaced", 0, 16)); // NOI18N
        jl_ordini.setModel(new javax.swing.AbstractListModel() {
            String[] strings = { };
            public int getSize() { return strings.length; }
            public Object getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(jl_ordini);

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel1.setText("Ordini da effettuare");

        jb_cucinacolori.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_cucinacolori.setText("CUCINA COLORI");
        jb_cucinacolori.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_cucinacolori.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_cucinacolori.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_cucinacolori.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_cucinacoloriMousePressed(evt);
            }
        });

        jb_gestione.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_gestione.setText("INFO");
        jb_gestione.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_gestione.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_gestione.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_gestione.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_gestioneMousePressed(evt);
            }
        });

        jb_nuovo2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_nuovo2.setText("REPORT");
        jb_nuovo2.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_nuovo2.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_nuovo2.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_nuovo2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_nuovo2MousePressed(evt);
            }
        });

        jb_giacenza.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_giacenza.setText("INSERIMENTO GIACENZA");
        jb_giacenza.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_giacenza.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_giacenza.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_giacenza.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_giacenzaMousePressed(evt);
            }
        });

        jb_giacenza1.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_giacenza1.setText("PRODOTTI PREMIO");
        jb_giacenza1.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_giacenza1.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_giacenza1.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_giacenza1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_giacenza1MousePressed(evt);
            }
        });

        jb_nuovo_prodotto.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jb_nuovo_prodotto.setText("INSERISCI NUOVO PRODOTTO");
        jb_nuovo_prodotto.setMaximumSize(new java.awt.Dimension(350, 40));
        jb_nuovo_prodotto.setMinimumSize(new java.awt.Dimension(350, 40));
        jb_nuovo_prodotto.setPreferredSize(new java.awt.Dimension(350, 40));
        jb_nuovo_prodotto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jb_nuovo_prodottoMousePressed(evt);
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
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(50, 50, 50)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jb_gestione, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_cucinacolori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_nuovo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_giacenza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_giacenza1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jb_nuovo_prodotto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jb_cucinacolori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jb_gestione, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jb_nuovo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jb_giacenza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jb_giacenza1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jb_nuovo_prodotto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_ordiniMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_ordiniMousePressed
	// TODO add your handling code here:
	if (jb_ordini.isEnabled() == true)
	{
	    ordini o = new ordini();
	}
    }//GEN-LAST:event_jb_ordiniMousePressed

    public void ordini()
    {
	System.out.println("ordini");
	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);

	    String s_sql_giacenza
		    = "SELECT codice_prodotto, SUM(numero_lotti) AS giac "
		    + "FROM prodotti_magazzino p "
		    + "GROUP BY codice_prodotto "
		    + "ORDER BY codice_prodotto";

	    String s_sql_scorta_min
		    = "SELECT codice, nome, (scorta_min_calcolata + qta_ordine_std) AS min_scorta " 
		    + "FROM archivio_prodotti "
		    + "WHERE uso = 't' "
		    + "AND tipo = 'colorante' "
		    + "AND stato_fisico = 'polvere' "
		    + "AND qta_ordine_std_manuale = 'f' "
		    + "AND (scorta_min_calcolata + qta_ordine_std) > 0 "
		    + "ORDER BY min_scorta DESC";

	    Vector v_par_giac = new Vector();
	    v_par_giac.add("codice");
	    v_par_giac.add("scatole");

	    Vector v_par_scorta_min = new Vector();
	    v_par_scorta_min.add("codice");
	    v_par_scorta_min.add("nome");
	    v_par_scorta_min.add("scatole");

	    System.out.println(s_sql_scorta_min);
	    System.out.println(s_sql_giacenza);

	    Vector v_giac = conPG.getResult(s_sql_giacenza, v_par_giac);	    
	    Vector v_scorta_min = conPG.getResult(s_sql_scorta_min, v_par_scorta_min);

	    Vector v_result_stringhe = new Vector();
	    v_result_stringhe.add("Prodotto///Giacenza///Scorta min.");

	    for (int j = 0; j < v_scorta_min.size(); j++)
	    {
		Hashtable ht_scorta_min = (Hashtable) v_scorta_min.get(j);
		boolean b_check = false;

		int i_giac = 0;
		int i_scorta_min = 0;

		for (int i = 0; i < v_giac.size(); i++)
		{
		    Hashtable ht_giac = (Hashtable) v_giac.get(i);
		    if (ht_giac.get("codice").equals(ht_scorta_min.get("codice")))
		    {
			b_check = true;

			try
			{
			    String s_scorta_min = (String) ht_scorta_min.get("scatole");
			    double d_temp = Double.parseDouble(s_scorta_min);
			    
			    i_scorta_min = met.approssimaIntero(d_temp / 25d, 1);
			}
			catch (java.lang.ClassCastException e)
			{
			}

			try
			{
			    String s_giac = (String) ht_giac.get("scatole");
			    i_giac = Integer.parseInt(s_giac);
			}
			catch (java.lang.ClassCastException e)
			{
			}
			System.out.println(ht_scorta_min.get("nome")
				+ ": " + i_giac + "/" + i_scorta_min);
			if (i_giac < i_scorta_min)
			{
			    System.out.println(ht_scorta_min.get("nome"));
			    v_result_stringhe.add(ht_scorta_min.get("nome") + "///"
				    + i_giac + "///" + i_scorta_min);
			}
			break;
		    }
		}

		if (b_check == false)
		{

		    try
		    {
			String s_scorta_min = (String) ht_scorta_min.get("scatole");
			double d_temp = Double.parseDouble(s_scorta_min);
			    
			i_scorta_min = met.approssimaIntero(d_temp / 25d, 1);
		    }
		    catch (java.lang.ClassCastException e)
		    {
		    }
		    
		    if (i_scorta_min > 0)
			v_result_stringhe.add(ht_scorta_min.get("nome") + "///"
				+ i_giac + "///" + i_scorta_min);
		}
	    }

	    final Vector v_lista_all = met.allineaAuto(v_result_stringhe, 4);

	    jl_ordini.removeAll();
	    jl_ordini.setModel(new javax.swing.AbstractListModel()
	    {
		String[] sa_search = allineaVisore(v_lista_all);

		public int getSize()
		{
		    return sa_search.length;
		}

		public Object getElementAt(int i)
		{
		    return sa_search[i];
		}
	    });	   

	    conPG.close();

	}
	catch (SQLException ex)
	{
	    System.out.println(ex.getMessage());
	}
    }

    public String[] allineaVisore(Vector v_lista_in)
    {
	Vector v_lista_vis = metAS.allineaAuto(v_lista_in, 3);

	String[] sa_lista2 = new String[v_lista_vis.size()];

	for (int i = 0; i < sa_lista2.length; i++)
	{
	    sa_lista2[i] = (String) v_lista_vis.get(i);
	}

	return sa_lista2;
    }

    private void jb_magazzinoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_magazzinoMousePressed
	// TODO add your handling code here:
	if (jb_magazzino.isEnabled() == true)
	{
	    magazzino m = new magazzino();
	}
    }//GEN-LAST:event_jb_magazzinoMousePressed

    private void jb_cucinacoloriMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_cucinacoloriMousePressed
	// TODO add your handling code here:
	if (jb_cucinacolori.isEnabled())
	{
	    cucina_colori c = new cucina_colori();
	}
    }//GEN-LAST:event_jb_cucinacoloriMousePressed

    private void jb_arriviMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_arriviMousePressed
	// TODO add your handling code here:
	if (jb_arrivi.isEnabled() == true)
	{
	    arrivi o = new arrivi();
	}
    }//GEN-LAST:event_jb_arriviMousePressed

    private void jb_gestioneMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_gestioneMousePressed
	// TODO add your handling code here:
	if (jb_gestione.isEnabled() == true)
	{
	    jf_listino lis = new jf_listino();
	}
    }//GEN-LAST:event_jb_gestioneMousePressed

    private void jb_nuovo1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_nuovo1MousePressed
	// TODO add your handling code here:
	if (jb_nuovo1.isEnabled() == true)
	{
	    ricetta_time ric = new ricetta_time();
	}
    }//GEN-LAST:event_jb_nuovo1MousePressed

    private void jb_nuovo2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_nuovo2MousePressed
	// TODO add your handling code here:

	if (!jb_nuovo2.isEnabled())
	    return;
	
	Object[] possibilities =
	{
	    "", "Esistenza magazzino", "Esistenza magazzino - lotti", "Consumo", "Consumo per lotto", "Costo totale"
	};
	
	String s = (String) JOptionPane.showInputDialog(
		this,
		"Esporta il seguente report:",
		"Esportazione",
		JOptionPane.PLAIN_MESSAGE,
		null,
		possibilities, "");

	if ((s != null) && (s.length() > 0))
	{
	    String file = "";
	    if (s.equals("Esistenza magazzino"))
	    {
		EXP_LottiProdotti elp = new EXP_LottiProdotti();
		file = elp.run(true);
	    }
	    else if (s.equals("Esistenza magazzino - lotti"))
	    {
		EXP_LottiProdotti elp = new EXP_LottiProdotti();
		file = elp.run(false);
	    }
	    else if (s.equals("Consumo"))
	    {
		EXP_SceltaExportMensile esem = new EXP_SceltaExportMensile(s);
		esem.run();
	    }

	    else if (s.equals("Costo totale") || s.equals("Consumo per lotto"))
	    {
		EXP_SceltaExport se = new EXP_SceltaExport(s);
		se.run();
	    }

	    if (file.equals("") == false)
	    {
		OpenDocument op = new OpenDocument(new File(file));
	    }
	}
    }//GEN-LAST:event_jb_nuovo2MousePressed

    private void jb_giacenzaMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_giacenzaMousePressed
	if (jb_giacenza.isEnabled())
	{
	    PPG_ShowDataTable ppgs = new PPG_ShowDataTable();
	    ppgs.run();
	}
    }//GEN-LAST:event_jb_giacenzaMousePressed

    private void jb_giacenza1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_giacenza1MousePressed
	if (jb_giacenza1.isEnabled())
	{
	    PPG_ShowDataTablePremio ppgp = new PPG_ShowDataTablePremio();
	    ppgp.run();
	}
    }//GEN-LAST:event_jb_giacenza1MousePressed

    private void jb_giacenza2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_giacenza2MousePressed
	// TODO add your handling code here:
	if (jb_giacenza2.isEnabled())
	{
	    GIAC_ShowData g = new GIAC_ShowData();
	    g.run();
	}
    }//GEN-LAST:event_jb_giacenza2MousePressed

    private void jb_documentazioneMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_documentazioneMousePressed
    {//GEN-HEADEREND:event_jb_documentazioneMousePressed
        if (jb_documentazione.isEnabled())
	{
	    jb_documentazione.setEnabled(false);
	    
	    final Attesa a = new Attesa(this, false);
	    
	    a.setAlwaysOnTop(true);
	    
	    SwingWorker<?, ?> worker = new SwingWorker()
	    {
		@Override
		protected Object doInBackground() throws Exception
		{
		    ViewSchedeInfo vsi = new ViewSchedeInfo();
	
		    vsi.run();
		    
		    return null;
		}
		
		protected void done()
		{
		  jb_documentazione.setEnabled(true);
		  a.dispose();
		}
	    };
	    
	    worker.execute();
	    
	    a.setVisible(true);
	}
    }//GEN-LAST:event_jb_documentazioneMousePressed

    private void jb_nuovo_prodottoMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_nuovo_prodottoMousePressed
    {//GEN-HEADEREND:event_jb_nuovo_prodottoMousePressed
	if (jb_nuovo_prodotto.isEnabled())
	{
	    NuovoProdotto np = new NuovoProdotto();

	    np.run();
	}
    }//GEN-LAST:event_jb_nuovo_prodottoMousePressed

    private void jb_documentazioneMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_documentazioneMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_jb_documentazioneMouseExited

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private my.metodi.Metodi met = new my.metodi.Metodi();
    private my.metodi.MetodiAS metAS = new my.metodi.MetodiAS();
    private MachineConfig mc = MachineConfig.getInstanceData();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton jb_arrivi;
    private javax.swing.JButton jb_cucinacolori;
    private javax.swing.JButton jb_documentazione;
    private javax.swing.JButton jb_gestione;
    private javax.swing.JButton jb_giacenza;
    private javax.swing.JButton jb_giacenza1;
    private javax.swing.JButton jb_giacenza2;
    private javax.swing.JButton jb_magazzino;
    private javax.swing.JButton jb_nuovo1;
    private javax.swing.JButton jb_nuovo2;
    private javax.swing.JButton jb_nuovo_prodotto;
    private javax.swing.JButton jb_ordini;
    private javax.swing.JList jl_ordini;
    // End of variables declaration//GEN-END:variables
}