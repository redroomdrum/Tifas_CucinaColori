package cucinacolorigestione;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.table.DefaultTableModel;
import my.metodi.*;

/**
 *
 * @author Paolo
 */
public class magazzino extends javax.swing.JFrame
{
    public magazzino()
    {
	initComponents();

	setDimensioneColonne();
	getGiacenzaMagazzino();
	
	met.centerFrame(this);
	this.setVisible(true);
    }

    private void setDimensioneColonne()
    {
	int i_dim_codice = 80;
	int i_dim_nome = 315;
	int i_dim_fornitore = 170;
	int i_dim_valori = 145;
	
	met.setLarghezzaColonna(jt_magazzino, i_dim_codice, "Codice");
	met.setLarghezzaColonna(jt_magazzino, i_dim_nome, "Nome");
	met.setLarghezzaColonna(jt_magazzino, i_dim_fornitore, "Fornitore");
	met.setLarghezzaColonna(jt_magazzino, i_dim_valori, "Giac. attuale.");
	met.setLarghezzaColonna(jt_magazzino, i_dim_valori, "Scorta min.");
	met.setLarghezzaColonna(jt_magazzino, i_dim_valori, "Consumo medio mensile");
	
	ArrayList<Integer> al_center = new ArrayList<>();
	
	al_center.add(0);
	al_center.add(3);
	al_center.add(4);
	al_center.add(5);
	
	met.centerTextInCol(jt_magazzino, al_center);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jtf_nome = new javax.swing.JTextField();
        jtf_fornitore = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jt_magazzino = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Giacenza coloranti");
        setResizable(false);

        jLabel9.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel9.setText("Nome colorante");
        jLabel9.setMaximumSize(new java.awt.Dimension(46, 25));
        jLabel9.setMinimumSize(new java.awt.Dimension(46, 25));

        jLabel10.setFont(new java.awt.Font("Verdana", 0, 18)); // NOI18N
        jLabel10.setText("Fornitore");
        jLabel10.setMaximumSize(new java.awt.Dimension(46, 25));
        jLabel10.setMinimumSize(new java.awt.Dimension(46, 25));

        jtf_nome.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N

        jtf_fornitore.setFont(new java.awt.Font("Monospaced", 0, 18)); // NOI18N

        jButton2.setFont(new java.awt.Font("Verdana", 0, 16)); // NOI18N
        jButton2.setText("CERCA");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent evt)
            {
                jButton2MousePressed(evt);
            }
        });

        jt_magazzino.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_magazzino.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Codice", "Nome", "Fornitore",
                "Giac. attuale.", "Scorta min.", "Consumo medio mensile"
            }
        )
        {
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        }
    );
    jt_magazzino.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_magazzino.setRowHeight(25);
    jScrollPane2.setViewportView(jt_magazzino);

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane2)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jtf_fornitore))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jtf_nome, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGap(0, 680, Short.MAX_VALUE)))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 643, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jtf_nome, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jtf_fornitore, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(66, 66, 66)
            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
	removeAllTableRows();
	getGiacenzaMagazzino();
    }//GEN-LAST:event_jButton2MousePressed

    private void removeAllTableRows()
    {
	DefaultTableModel dm = (DefaultTableModel)jt_magazzino.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);
    }
    
    private void getGiacenzaMagazzino()
    {
	// giacenza
	Vector v_par_g = new Vector();
	v_par_g.add("id");
	v_par_g.add("giacenza");

	String s_sql_giacenza = "SELECT codice_prodotto, "
		+ " sum(numero_lotti*peso_lotto) from prodotti_magazzino"
		+ " group by codice_prodotto ";

	Hashtable ht_giacenza = new Hashtable();

	try
	{
	    ConnessionePG con_g = new ConnessionePG(dbTifas);
	    Vector v_res_g = con_g.getResult(s_sql_giacenza, v_par_g);
	    
	    con_g.close();
	    
	    for (int i = 0; i < v_res_g.size(); i++)
	    {
		Hashtable ht_temp = (Hashtable) v_res_g.get(i);
		String s_codice = (String) ht_temp.get("id");
		String s_g = (String) ht_temp.get("giacenza");
		
		ht_giacenza.put(s_codice, s_g);
	    }
	    
	    System.out.println(s_sql_giacenza);
	    metAS.printSingleHashFiltered(ht_giacenza, 0);
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(magazzino.class.getName()).log(Level.SEVERE, null, ex);
	    System.out.println(ex.getMessage());
	}

	// consume medio e scorta min 
	Calendar cal_start_cc = new GregorianCalendar(2013, 8, 1); //01/09/13
	Calendar cal_now = new GregorianCalendar();
	Calendar cal_start = null;

	String s_data_start = "";
	double d_mesi = 10.5;

	long dallaDataMilliSecondi = cal_start_cc.getTimeInMillis();
	long allaDataMilliSecondi = cal_now.getTimeInMillis();
	long millisecondiFraDueDate
		= allaDataMilliSecondi - dallaDataMilliSecondi;
	// conversione in giorni con la divisione intera  
	double giorniFraDueDate_DivInt
		= millisecondiFraDueDate / 86400000;

	if (giorniFraDueDate_DivInt > 365.0)
	{
	    cal_start = cal_now;
	    cal_start.add(Calendar.YEAR, -1);
	    s_data_start = met.getCalToString(cal_start);
	}
	else
	{
	    giorniFraDueDate_DivInt = giorniFraDueDate_DivInt - 15;
	    d_mesi = giorniFraDueDate_DivInt / 30;
	    s_data_start = "2013-09-01";
	}

	try
	{
	    ConnessionePG conPG = new ConnessionePG(dbTifas);
	    Vector v_par = new Vector();
	    v_par.add("id");
	    v_par.add("nome");
	    v_par.add("fornitore");
	    v_par.add("scorta minima");
	    v_par.add("consumo");

	    String s_sql = "SELECT ap.codice, ap.nome, f.nome, ap.scorta_min, SUM(cc.peso_lotto)"
		    + " FROM prodotti_uso_cc cc, archivio_prodotti ap, "
		    + " archivio_prodotti2fornitore ap2f, fornitore f "
		    + " WHERE ap.codice = ap2f.codice_prodotto "
		    + " AND ap2f.codice_fornitore = f.codice "
		    + " AND ap2f.codice_prodotto = cc.id_prodotto "
		    + " AND ap2f.codice_fornitore = cc.codice_fornitore "
		    + " AND cc.data_inserimento > '" + s_data_start + "' ";

	    String codice_prodotto_filtro = jtf_nome.getText();

	    if (codice_prodotto_filtro != null && !codice_prodotto_filtro.isEmpty())
		codice_prodotto_filtro = codice_prodotto_filtro.trim().replaceAll(" +", " ").trim().toUpperCase();
	    else
		codice_prodotto_filtro = "";
	    
	    ArrayList<String> al_filtro_codice = new ArrayList<>();

	    for (String s : codice_prodotto_filtro.split(" "))
		al_filtro_codice.add(s);

	    String s_filtro_codice = String.join("%", al_filtro_codice);

	    if (!codice_prodotto_filtro.isEmpty())
		s_sql = s_sql + " AND (ap.nome LIKE '%" + s_filtro_codice + "%' OR "
			+ "ap.codice LIKE '%" + s_filtro_codice + "%')";

	    if (!jtf_fornitore.getText().equals(""))
		s_sql = s_sql + " AND f.nome LIKE '%"
			+ jtf_fornitore.getText().trim().toUpperCase() + "%' ";

	    s_sql = s_sql + " GROUP BY ap.codice,ap.nome,f.nome, ap.scorta_min"
		    + " ORDER BY f.nome, ap.nome";

	    Vector v_res = conPG.getResult(s_sql, v_par);

	    System.out.println(v_res.size() + " " + s_sql);
	    conPG.close();
	    
	    DefaultTableModel dtm = (DefaultTableModel)jt_magazzino.getModel();

	    if (v_res.size() >= 0)
		for (int i = 0; i < v_res.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_res.get(i);
		    String s_g = (String) ht_giacenza.get((String) ht_temp.get("id"));
		    int i_cons_periodo = Integer.parseInt((String) ht_temp.get("consumo"));
		    double d_consumo_medio = i_cons_periodo / d_mesi;
		    int i_consumo_medio = 0;
		    int i_scorta_min = 0;
		    
		    if (d_consumo_medio >= 100)
			i_consumo_medio = met.approssimaIntero(d_consumo_medio, 5);
		    else
			i_consumo_medio = met.approssimaIntero(d_consumo_medio, 1);
		    
		    try
		    {
			i_scorta_min = Integer.parseInt((String) ht_temp.get("scorta minima"));
			i_scorta_min = i_scorta_min * 25;
		    }
		    catch (NumberFormatException ex) { }
		    
		    try
		    {
			if (s_g.equals("null") == true)
			    s_g = "0";
		    }
		    catch (NullPointerException e)
		    {
			s_g = "0";
		    }

		    Vector v_row = new Vector();
		    
		    v_row.add((String) ht_temp.get("id"));
		    v_row.add((String) ht_temp.get("nome"));
		    v_row.add((String) ht_temp.get("fornitore"));
		    v_row.add(s_g);
		    v_row.add(Integer.toString(i_scorta_min));
		    v_row.add(Integer.toString(i_consumo_medio));
		    
		    dtm.addRow(v_row);
		}
	}
	catch (SQLException ex)
	{
	    Logger.getLogger(magazzino.class.getName()).log(Level.SEVERE, null, ex);
	}

    }

    private MetodiAS metAS = new MetodiAS();
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jt_magazzino;
    private javax.swing.JTextField jtf_fornitore;
    private javax.swing.JTextField jtf_nome;
    // End of variables declaration//GEN-END:variables
}