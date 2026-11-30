package prodotti_giac_premio;

import fornitore.FornitoreSing;
import java.awt.event.ItemEvent;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class PPG_ShowDataTable extends javax.swing.JFrame
{    
    public PPG_ShowDataTable()
    {
	initComponents();
        
	if (met.getNomePC().equals("CUC-COL-2") == false){
        //    jb_insert_data.setEnabled(false);
        //    jb_insert_data.setVisible(false);
        }
    }
    
    public void run()
    {
	jt_dati_polveri.getTableHeader().setReorderingAllowed(false);
	
	setColumnStyle();
	//setLockedCol();
	getDatiProdotti("liquido");
	getGiacenzeProdotto(2019);
	insertDatiTable();
	setJCBAnno();
	
	met.centerFrame(this);
	this.setVisible(true);
    }
    
    private void setLockedCol()
    {
	al_locked_col.add(0);
	al_locked_col.add(1);
	al_locked_col.add(2);
	
	int current_month = getCurrentMonth() + 3;
	int max_edit_month = current_month - 1;
	
	for (int i = 3; i < max_edit_month; i++)
	    al_locked_col.add(i);
	
	for (int i = current_month + 1; i < 15; i++)
	    al_locked_col.add(i);
        
	if (met.getNomePC().equals("CUC-COL-2") == false)
            for (int i = 3; i <= 15; i++)
                al_locked_col.add(i);
    }
    
    private void setJCBAnno()
    {
	try
	{
	    int min_anno = getCurrentYear();
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT MIN(data_giacenza) "
		    + "FROM prodotti_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    if (!v_res.isEmpty())
	    {
		Hashtable ht = (Hashtable)v_res.get(0);
		
		if (ht.get("MIN(data_giacenza)") != null)
		    min_anno = getAnnoByData((String)ht.get("MIN(data_giacenza)"));
	    }
	    
	    if (min_anno == getCurrentYear())
		jcb_year.addItem(Integer.toString(min_anno));
	    else
		for (int i = min_anno; i <= getCurrentYear(); i++)
		    jcb_year.addItem(Integer.toString(i));
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private void getDatiProdotti(String tipo)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT ap.codice, ap.nome, f.nome "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.stato_fisico = '" + tipo + "' "
		    + "AND ap.tipo = 'prodotto' "
		    + "AND ap.utilizzo NOT LIKE '%manutenzione%' "
		    + "ORDER BY ap.nome, f.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable)o;
		String nome = (String)ht.get("ap.nome");
		String codice = (String)ht.get("ap.codice");
		String fornitore = (String)ht.get("f.nome");
		PPG_ProdottoDati ppg_pd = new PPG_ProdottoDati();
		
		ppg_pd.setCodice(codice);
		ppg_pd.setNome(nome);
		ppg_pd.setFornitore(fornitore);
		
		al_dati_prod.add(ppg_pd);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private void getGiacenzeProdotto(int anno)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String s_in_prod = "";
	    
	    for (int i = 0; i < al_dati_prod.size(); i++)
	    {
		if (i == 0)
		    s_in_prod = "'" + al_dati_prod.get(i).getCodice() + "'";
		else
		    s_in_prod += ",'" + al_dati_prod.get(i).getCodice() + "'";
	    }
	    
	    String sql_select = "SELECT pg.codice_prodotto, pg.data_giacenza, pg.qta, f.nome "
		    + "FROM prodotti_giacenza pg, fornitore f "
		    + "WHERE pg.codice_fornitore = f.codice "
		    + "AND pg.codice_prodotto IN (" + s_in_prod + ") "
		    + "AND pg.data_giacenza >= '" + anno + "-01-01' "
		    + "AND pg.data_giacenza <= '" + anno + "-12-31' "
		    + "AND f.attivo = 't' "
		    + "ORDER BY pg.data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    	    
	    con.close();

	    if (!v_res.isEmpty())
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String codice = (String)ht.get("pg.codice_prodotto");
		    String fornitore = (String)ht.get("f.nome");
		    String s_data = (String)ht.get("pg.data_giacenza");
		    Date d_data = sdf.parse(s_data);
		    int qta = Integer.parseInt((String)ht.get("pg.qta"));
		    
		    for (PPG_ProdottoDati dato : al_dati_prod)
			if (dato.getCodice().equals(codice) && dato.getFornitore().equals(fornitore))
			    dato.addGiacenza(d_data, qta);
		}
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
	catch (ParseException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }
    
    private void insertDatiTable()
    {
	removeTableRow();
	
	DefaultTableModel dtm = (DefaultTableModel)jt_dati_polveri.getModel();
	int counter = 0;
	
	for (PPG_ProdottoDati dato : al_dati_prod)
	{
	    Vector v_row = new Vector();
	    
	    v_row.add(dato.getCodice());
	    v_row.add(dato.getNome());
	    v_row.add(dato.getFornitore());
	    
	    for (int i = 0; i < 12; i++)
		v_row.add("");
	    
	    dtm.addRow(v_row);
	    
	    TreeMap<Date, Integer> tm_giac = dato.getTmGiacenzaMese();
	    
	    if (!tm_giac.isEmpty())
		for (Map.Entry<Date, Integer> entry : tm_giac.entrySet())
		{
		    int mese = getMeseByData(sdf.format(entry.getKey()));
		    
		    jt_dati_polveri.setValueAt(entry.getValue(), counter, mese + 2);
		}
	    
	    counter++;
	}
    }
    
    private int getMeseByData(String data)
    {
	String[] spl = data.split("-");
	
	return Integer.parseInt(spl[1]);
    }

    private int getAnnoByData(String data)
    {
	String[] spl = data.split("-");
	
	return Integer.parseInt(spl[0]);
    }
    
    private int getCurrentYear()
    {
	return Calendar.getInstance().get(Calendar.YEAR);
    }
    
    private int getCurrentMonth()
    {
	return Calendar.getInstance().get(Calendar.MONTH);
    }
    
    private void removeTableRow()
    {
	DefaultTableModel dm = (DefaultTableModel)jt_dati_polveri.getModel();
	int rowCount = dm.getRowCount();
	
	for (int i = rowCount - 1; i >= 0; i--) 
	    dm.removeRow(i);
    }
    
    private void setColumnStyle()
    {
	int i_codice_larghezza = 65;
	int i_nome_larghezza = 235;
	int i_fornitore_larghezza = 160;
	int i_mese_larghezza = 70;
        
	met.setLarghezzaColonna(jt_dati_polveri, i_codice_larghezza, "Codice");
	met.setLarghezzaColonna(jt_dati_polveri, i_nome_larghezza, "Nome");
	met.setLarghezzaColonna(jt_dati_polveri, i_fornitore_larghezza, "Fornitore");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Gennaio");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Febbraio");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Marzo");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Aprile");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Maggio");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Giugno");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Luglio");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Agosto");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Settembre");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Ottobre");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Novembre");
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Dicembre");
	
	ArrayList<Integer> al_center_cell = new ArrayList<>();
	
	for (int i = 0; i < jt_dati_polveri.getColumnCount(); i++)
	    al_center_cell.add(i);
	
	met.centerTextInCol(jt_dati_polveri, al_center_cell);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jScrollPane1 = new javax.swing.JScrollPane();
        jt_dati_polveri = new javax.swing.JTable();
        jl_anno = new javax.swing.JLabel();
        jcb_year = new javax.swing.JComboBox<>();
        jb_insert_data = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jl_stato_fisico = new javax.swing.JLabel();
        jcb_fisico = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1350, 650));
        setResizable(false);

        jt_dati_polveri.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_dati_polveri.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
            },
            new String []
            {
                "Codice", "Nome", "Fornitore",
                "Gennaio", "Febbraio", "Marzo", "Aprile", "Maggio", "Giugno",
                "Luglio", "Agosto", "Settembre", "Ottobre", "Novembre", "Dicembre"
            }
        )
        {
            public boolean isCellEditable(int row, int col)
            {
                if (al_locked_col.contains(col))
                return false;
                else
                {
                    return true;
                }
            }
        }
    );
    jt_dati_polveri.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_dati_polveri.setRowHeight(35);
    jt_dati_polveri.addMouseListener(new java.awt.event.MouseAdapter()
    {
        public void mousePressed(java.awt.event.MouseEvent evt)
        {
            jt_dati_polveriMousePressed(evt);
        }
    });
    jScrollPane1.setViewportView(jt_dati_polveri);

    jl_anno.setFont(new java.awt.Font("Verdana", 1, 12)); // NOI18N
    jl_anno.setText("Anno:");

    jcb_year.setFont(new java.awt.Font("Verdana", 0, 11)); // NOI18N
    jcb_year.addItemListener(new java.awt.event.ItemListener()
    {
        public void itemStateChanged(java.awt.event.ItemEvent evt)
        {
            jcb_yearItemStateChanged(evt);
        }
    });

    jb_insert_data.setFont(new java.awt.Font("Verdana", 1, 12)); // NOI18N
    jb_insert_data.setText("Inserisci");
    jb_insert_data.addMouseListener(new java.awt.event.MouseAdapter()
    {
        public void mousePressed(java.awt.event.MouseEvent evt)
        {
            jb_insert_dataMousePressed(evt);
        }
    });

    jLabel1.setFont(new java.awt.Font("Verdana", 1, 18)); // NOI18N
    jLabel1.setText("Prodotti - Giacenze fine mese");

    jl_stato_fisico.setFont(new java.awt.Font("Verdana", 1, 12)); // NOI18N
    jl_stato_fisico.setText("Stato fisico:");

    jcb_fisico.setFont(new java.awt.Font("Verdana", 0, 11)); // NOI18N
    jcb_fisico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Polvere", "Liquido" }));
    jcb_fisico.addItemListener(new java.awt.event.ItemListener()
    {
        public void itemStateChanged(java.awt.event.ItemEvent evt)
        {
            jcb_fisicoItemStateChanged(evt);
        }
    });

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane1)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jl_anno)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jcb_year, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addComponent(jl_stato_fisico)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jcb_fisico, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 809, Short.MAX_VALUE)
                    .addComponent(jb_insert_data, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jLabel1)
                    .addGap(0, 0, Short.MAX_VALUE)))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jLabel1)
            .addGap(28, 28, 28)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jl_anno)
                .addComponent(jcb_year, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jb_insert_data)
                .addComponent(jl_stato_fisico)
                .addComponent(jcb_fisico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(18, 18, 18)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 523, Short.MAX_VALUE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jcb_yearItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_jcb_yearItemStateChanged
    {//GEN-HEADEREND:event_jcb_yearItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED)
	{
	    al_dati_prod = new ArrayList<>();
	    
	    getDatiProdotti(jcb_fisico.getSelectedItem().toString().toLowerCase());
	    getGiacenzeProdotto(Integer.parseInt(jcb_year.getSelectedItem().toString()));
	    insertDatiTable();
	}
    }//GEN-LAST:event_jcb_yearItemStateChanged

    private void jb_insert_dataMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_insert_dataMousePressed
    {//GEN-HEADEREND:event_jb_insert_dataMousePressed
        try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    DefaultTableModel dtm = (DefaultTableModel)jt_dati_polveri.getModel();
	    int selected_year = Integer.parseInt(jcb_year.getSelectedItem().toString());

	    for (int i = 0; i < dtm.getRowCount(); i++)
	    {
		String codice = dtm.getValueAt(i, 0).toString();
		String fornitore = dtm.getValueAt(i, 2).toString();
		String codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(fornitore).getCodice();
		TreeMap<Integer, Integer> tm_dati_mese = new TreeMap<>();

		for (int j = 3; j < 15; j++)
		{
		    String cell_val = dtm.getValueAt(i, j).toString();

		    if (!cell_val.equals(""))
		    {
			try
			{
			    int i_val = Integer.parseInt(cell_val);

			    if (i_val >= 0)
				tm_dati_mese.put(j - 2, i_val);
			    else
				JOptionPane.showMessageDialog(this, 
					"Inserire solo numeri interi maggiori o uguali zero come giacenza",
					"Formato errato",
					JOptionPane.WARNING_MESSAGE);
			}
			catch (NumberFormatException ex) 
			{
			    JOptionPane.showMessageDialog(this, 
				    "Inserire solo numeri interi maggiori di zero come giacenza",
				    "Formato errato",
				    JOptionPane.WARNING_MESSAGE);
			}
		    }
		}

		for (Map.Entry<Integer, Integer> entry : tm_dati_mese.entrySet())
		{
		    String sql_delete = "DELETE FROM prodotti_giacenza "
			    + "WHERE codice_prodotto = '" + codice + "' "
			    + "AND data_giacenza = '" + selected_year + "-" + entry.getKey() + "-1' "
			    + "AND codice_fornitore = '" + codice_fornitore + "' ";
		    String sql_insert = "INSERT INTO prodotti_giacenza (codice_prodotto, data_giacenza, qta, codice_fornitore) "
			    + "VALUES('" + codice + "', "
			    + "'" + selected_year + "-" + entry.getKey() + "-1', "
			    + entry.getValue() + ", "
			    + "'" + codice_fornitore + "')";
		    
		    con.update(sql_delete);
		    con.update(sql_insert);
		}
	    }
	    
	    con.close();
	    
	    JOptionPane.showMessageDialog(this, 
		    "Inserimento effettuato correttamente",
		    "",
		    JOptionPane.INFORMATION_MESSAGE);
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }//GEN-LAST:event_jb_insert_dataMousePressed

    private void jt_dati_polveriMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jt_dati_polveriMousePressed
    {//GEN-HEADEREND:event_jt_dati_polveriMousePressed
        int sel_col = jt_dati_polveri.getSelectedColumn();
	
	if (sel_col > -1 && sel_col < 15 && !al_locked_col.contains(sel_col))
	    jt_dati_polveri.setValueAt("", jt_dati_polveri.getSelectedRow(), sel_col);
    }//GEN-LAST:event_jt_dati_polveriMousePressed

    private void jcb_fisicoItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_jcb_fisicoItemStateChanged
    {//GEN-HEADEREND:event_jcb_fisicoItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED)
	{
	    al_dati_prod = new ArrayList<>();
	    
	    getDatiProdotti(jcb_fisico.getSelectedItem().toString().toLowerCase());
	    getGiacenzeProdotto(Integer.parseInt(jcb_year.getSelectedItem().toString()));
	    insertDatiTable();
	}
    }//GEN-LAST:event_jcb_fisicoItemStateChanged

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton jb_insert_data;
    private javax.swing.JComboBox<String> jcb_fisico;
    private javax.swing.JComboBox<String> jcb_year;
    private javax.swing.JLabel jl_anno;
    private javax.swing.JLabel jl_stato_fisico;
    private javax.swing.JTable jt_dati_polveri;
    // End of variables declaration//GEN-END:variables

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private my.metodi.Metodi met = new my.metodi.Metodi();
    private ArrayList<PPG_ProdottoDati> al_dati_prod = new ArrayList<>();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private ArrayList<Integer> al_locked_col = new ArrayList<>();
}