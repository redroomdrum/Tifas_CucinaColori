package prodotti_giac_premio;

import fornitore.FornitoreSing;
import java.awt.event.ItemEvent;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class PPG_ShowDataTablePremio extends javax.swing.JFrame
{    
    public PPG_ShowDataTablePremio()
    {
	initComponents();
    }
    
    public void run()
    {
	jt_dati_polveri.getTableHeader().setReorderingAllowed(false);
	
	setColumnStyle();
	setLockedCol();
	getDatiProdotti();
	getGiacenzeProdotto(2018);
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
    }
    
    private void setJCBAnno()
    {
	int min_year = 2018;
	int current_year = getCurrentYear();
	
	for (int i = min_year; i <= current_year; i++)
	    jcb_year.addItem(Integer.toString(i));
    }
    
    private void getDatiProdotti()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT ap.codice, ap.nome, f.nome, ap.stato_fisico, ap.premio "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.tipo = 'prodotto' "
		    + "AND ap.utilizzo NOT LIKE '%manutenzione%' "
		    + "AND ap.premio IS NOT NULL "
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
		String stato_fisico = (String)ht.get("ap.stato_fisico");
		int premio = Integer.parseInt((String)ht.get("ap.premio"));
		PPG_ProdottoDatiPremio ppg_pd = new PPG_ProdottoDatiPremio();
		
		ppg_pd.setCodice(codice);
		ppg_pd.setNome(nome);
		ppg_pd.setFornitore(fornitore);
		ppg_pd.setStatoFisico(stato_fisico);
		ppg_pd.setPremio(premio);
		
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
	    
	    String sql_select = "SELECT codice_prodotto, data_giacenza, qta, codice_fornitore "
		    + "FROM prodotti_giacenza "
		    + "WHERE codice_prodotto IN (" + s_in_prod + ") "
		    + "AND data_giacenza >= '" + anno + "-01-01' "
		    + "AND data_giacenza <= '" + anno + "-12-31' "
		    + "ORDER BY data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    if (!v_res.isEmpty())
	    {
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String codice = (String)ht.get("codice_prodotto");
		    String codice_fornitore = (String)ht.get("codice_fornitore");
		    String nome_fornitore = FornitoreSing.getInstance().getFornitoreByCodice(codice_fornitore).getNome();
		    String s_data = (String)ht.get("data_giacenza");
		    Date d_data = sdf.parse(s_data);
		    int qta = Integer.parseInt((String)ht.get("qta"));
		    
		    for (PPG_ProdottoDatiPremio dato : al_dati_prod)
			if (dato.getCodice().equals(codice) && dato.getFornitore().equals(nome_fornitore))
			{
			    if (dato.getStatoFisico().equals("polvere"))
			    {
				String s_data_start = getDataInizioMese(d_data);
				String s_data_end = getDataFineMese(d_data);
				String sql_select_arrivi = "SELECT SUM(peso_lotto * numero_lotti) "
					+ "FROM prodotti_in "
					+ "WHERE codice_prodotto = '" + dato.getCodice() + "' "
					+ "AND data_arrivo >= '" + s_data_start + " 00:00:00' "
					+ "AND data_arrivo <= '" + s_data_end + " 23:59:59' "
					+ "AND codice_fornitore = '" + codice_fornitore + "' "
					+ "GROUP BY codice_prodotto" ;
				System.out.println(sql_select_arrivi);
				Vector v_res_arrivi = con.getResult(sql_select_arrivi);
				int tot_arrivi = 0;
				
				if (!v_res_arrivi.isEmpty())
				{
				    Hashtable ht_arrivi = (Hashtable)v_res_arrivi.get(0);
				    
				    tot_arrivi = Integer.parseInt((String)ht_arrivi.get("SUM(peso_lotto * numero_lotti)"));
				}
				
				dato.addArrivo(sdf.format(d_data), tot_arrivi);
			    }
			    else if (dato.getStatoFisico().equals("liquido"))
			    {
				String s_data_start = getDataInizioMese(d_data);
				String s_data_end = getDataFineMese(d_data);
				String sql_select_aperti = "SELECT SUM(peso_lotto) "
					+ "FROM prodotti_uso_cc "
					+ "WHERE id_prodotto = '" + dato.getCodice() + "' "
					+ "AND data_inserimento >= '" + s_data_start + " 00:00:00' "
					+ "AND data_inserimento <= '" + s_data_end + " 23:59:59' "
					+ "AND codice_fornitore = '" + codice_fornitore + "' "
					+ "GROUP BY id_prodotto" ;
				System.out.println(sql_select_aperti);
				Vector v_res_aperti = con.getResult(sql_select_aperti);
				int tot_aperti = 0;
				
				if (!v_res_aperti.isEmpty())
				{
				    Hashtable ht_arrivi = (Hashtable)v_res_aperti.get(0);
				    
				    tot_aperti = Integer.parseInt((String)ht_arrivi.get("SUM(peso_lotto)"));
				}
				
				dato.addArrivo(sdf.format(d_data), tot_aperti);
			    }
			    dato.addGiacenza(sdf.format(d_data), qta);
			}			
		}
	    }
	    	    
	    con.close();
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
    
    private String getPrecMonth(String s)
    {
	Calendar c = Calendar.getInstance();
	
	try
	{
	    c.setTime(sdf.parse(s));
	}
	catch (ParseException ex)
	{
	    System.out.println(ex.getMessage());
	}
	
	c.set(Calendar.MONTH, c.get(Calendar.MONTH) - 1);
	
	return sdf.format(c.getTime());
    }
    
    private String getDataInizioMese(Date d)
    {
	String s_data = sdf.format(d);
	
	return s_data.split("-")[0] + "-" + s_data.split("-")[1] + "-1";
    }
    
    private String getDataFineMese(Date d)
    {
	Calendar c = Calendar.getInstance();
	
	c.setTime(d);
	c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
	
	return sdf.format(c.getTime());
    }
    
    private TreeMap<Integer, Vector> composeTmRighe()
    {
	int counter = 0;
	TreeMap<Integer, Vector> tm_righe = new TreeMap<>();
	
	for (PPG_ProdottoDatiPremio dato : al_dati_prod)
	{
	    Vector v_row = new Vector();
	    
	    v_row.add(dato.getCodice());
	    v_row.add(dato.getNome());
	    
	    for (int i = 0; i < 12; i++)
		v_row.add("");
	    
	    TreeMap<String, Integer> tm_giac = dato.getTmGiacenzaMese();
	    
	    if (!tm_giac.isEmpty())
	    {
		if (dato.getStatoFisico().equals("polvere"))
		{
		    TreeMap<String, Integer> tm_arrivi = dato.getTmArriviMese();
		    
		    for (Map.Entry<String, Integer> entry : tm_giac.entrySet())
		    {		    
			int mese = getMeseByData(entry.getKey());
			int arrivo = tm_arrivi.get(entry.getKey());
			int giac_attuale = entry.getValue();
			Integer giac_precedente = tm_giac.get(getPrecMonth(entry.getKey()));
			
			if (giac_precedente == null)
			    v_row.set(mese + 1, "");
			else
			{
			    int giac = giac_precedente + arrivo - giac_attuale;
			    
			    v_row.set(mese + 1, giac + "");
			}
		    }
		}
		else if (dato.getStatoFisico().equals("liquido"))
		{
		    TreeMap<String, Integer> tm_arrivi = dato.getTmArriviMese();
		    
		    for (Map.Entry<String, Integer> entry : tm_giac.entrySet())
		    {
			int mese = getMeseByData(entry.getKey());
			int arrivo = tm_arrivi.get(entry.getKey());
			int giac_attuale = entry.getValue();
			Integer giac_precedente = tm_giac.get(getPrecMonth(entry.getKey()));
			
			if (mese == 2 && getCurrentYear() == 2018)
			    v_row.set(mese + 1, "");
			else
			{
			    if (giac_precedente == null)
			    v_row.set(mese + 1, "");
			    else
			    {
				int giac = giac_precedente + arrivo - giac_attuale;
			    
				v_row.set(mese + 1, giac + "");
			    }
			}
		    }
		}
	    }
	    
	    v_row.add(dato.getPremio());
	    
	    tm_righe.put(counter, v_row);
	    
	    counter++;
	}
	
	return tm_righe;
    }
    
    private void insertDatiTable()
    {
	removeTableRow();
	
	DefaultTableModel dtm = (DefaultTableModel)jt_dati_polveri.getModel();
	TreeMap<Integer, Vector> tm_righe = composeTmRighe();
	ArrayList<Integer> al_premi = getPremi();
	TreeMap<Integer, ArrayList<Integer>> tm_premio2riga = new TreeMap<>();
	
	for (Integer i_premio : al_premi)
	    tm_premio2riga.put(i_premio, getVectorIndexPremio(tm_righe, i_premio));
	
	for (Map.Entry<Integer, ArrayList<Integer>> entry : tm_premio2riga.entrySet())
	{
	    ArrayList<Integer> al_indici_righe = entry.getValue();
	    Vector v_row = new Vector();
	    int totale_riga = 0;
	    String s_codice = "";
	    String s_nome = "";
	    String s_gennaio = "";
	    String s_febbraio = "";
	    String s_marzo = "";
	    String s_aprile = "";
	    String s_maggio = "";
	    String s_giugno = "";
	    String s_luglio = "";
	    String s_agosto = "";
	    String s_settembre = "";
	    String s_ottobre = "";
	    String s_novembre = "";
	    String s_dicembre = "";
	    
	    if (al_indici_righe.size() == 1)
	    {
		Vector v = tm_righe.get(al_indici_righe.get(0));
		
		s_codice = (String)v.get(0);
		s_nome = (String)v.get(1);
		s_gennaio = (String)v.get(2);
		s_febbraio = (String)v.get(3);
		s_marzo = (String)v.get(4);
		s_aprile = (String)v.get(5);
		s_maggio = (String)v.get(6);
		s_giugno = (String)v.get(7);
		s_luglio = (String)v.get(8);
		s_agosto = (String)v.get(9);
		s_settembre = (String)v.get(10);
		s_ottobre = (String)v.get(11);
		s_novembre = (String)v.get(12);
		s_dicembre = (String)v.get(13);	
		
		ArrayList<String> al_mesi = new ArrayList<>();
		
		al_mesi.add(s_gennaio);
		al_mesi.add(s_febbraio);
		al_mesi.add(s_marzo);
		al_mesi.add(s_aprile);
		al_mesi.add(s_maggio);
		al_mesi.add(s_giugno);
		al_mesi.add(s_luglio);
		al_mesi.add(s_agosto);
		al_mesi.add(s_settembre);
		al_mesi.add(s_ottobre);
		al_mesi.add(s_novembre);
		al_mesi.add(s_dicembre);
		
		totale_riga = getSommaMesi(al_mesi);
	    }
	    else if (!al_indici_righe.isEmpty())
	    {
		s_codice = "<html>";
		s_nome = "<html>";		
		
		for (int i = 0; i < al_indici_righe.size(); i++)
		{
		    Vector v = tm_righe.get(al_indici_righe.get(i));
		    String s_codice_temp = (String)v.get(0);
		    String s_nome_temp = (String)v.get(1);
		    String s_gennaio_temp = (String)v.get(2);
		    String s_febbraio_temp = (String)v.get(3);
		    String s_marzo_temp = (String)v.get(4);
		    String s_aprile_temp = (String)v.get(5);
		    String s_maggio_temp = (String)v.get(6);
		    String s_giugno_temp = (String)v.get(7);
		    String s_luglio_temp = (String)v.get(8);
		    String s_agosto_temp = (String)v.get(9);
		    String s_settembre_temp = (String)v.get(10);
		    String s_ottobre_temp = (String)v.get(11);
		    String s_novembre_temp = (String)v.get(12);
		    String s_dicembre_temp = (String)v.get(13);	
		    
		    if (i == 0)
		    {
			s_codice += s_codice_temp;
			s_nome += s_nome_temp;
			s_gennaio = s_gennaio_temp;
			s_febbraio = s_febbraio_temp;
			s_marzo = s_marzo_temp;
			s_aprile = s_aprile_temp;
			s_maggio = s_maggio_temp;
			s_giugno = s_giugno_temp;
			s_luglio = s_luglio_temp;
			s_agosto = s_agosto_temp;
			s_settembre = s_settembre_temp;
			s_ottobre = s_ottobre_temp;
			s_novembre = s_novembre_temp;
			s_dicembre = s_dicembre_temp;
		    }
		    else
		    {
			if (!s_codice.contains(s_codice_temp))
			    s_codice += "<br/>" + s_codice_temp;
			
			if (!s_nome.contains(s_nome_temp))
			    s_nome += "<br/>" + s_nome_temp;
			
			s_gennaio = getSommaMeseCella(s_gennaio, s_gennaio_temp);
			s_febbraio = getSommaMeseCella(s_febbraio, s_febbraio_temp);
			s_marzo = getSommaMeseCella(s_marzo, s_marzo_temp);
			s_aprile = getSommaMeseCella(s_aprile, s_aprile_temp);
			s_maggio = getSommaMeseCella(s_maggio, s_maggio_temp);
			s_giugno = getSommaMeseCella(s_giugno, s_giugno_temp);
			s_luglio = getSommaMeseCella(s_luglio, s_luglio_temp);
			s_agosto = getSommaMeseCella(s_agosto, s_agosto_temp);
			s_settembre = getSommaMeseCella(s_settembre, s_settembre_temp);
			s_ottobre = getSommaMeseCella(s_ottobre, s_ottobre_temp);
			s_novembre = getSommaMeseCella(s_novembre, s_novembre_temp);
			s_dicembre = getSommaMeseCella(s_dicembre, s_dicembre_temp);
		    }
		    
		    ArrayList<String> al_mesi = new ArrayList<>();
		
		    al_mesi.add(s_gennaio_temp);
		    al_mesi.add(s_febbraio_temp);
		    al_mesi.add(s_marzo_temp);
		    al_mesi.add(s_aprile_temp);
		    al_mesi.add(s_maggio_temp);
		    al_mesi.add(s_giugno_temp);
		    al_mesi.add(s_luglio_temp);
		    al_mesi.add(s_agosto_temp);
		    al_mesi.add(s_settembre_temp);
		    al_mesi.add(s_ottobre_temp);
		    al_mesi.add(s_novembre_temp);
		    al_mesi.add(s_dicembre_temp);

		    totale_riga += getSommaMesi(al_mesi);
		}
		
		s_codice += "</html>";
		s_nome += "</html>";
	    }
	    
	    v_row.add(s_codice);
	    v_row.add(s_nome);
	    v_row.add(s_gennaio);
	    v_row.add(s_febbraio);
	    v_row.add(s_marzo);
	    v_row.add(s_aprile);
	    v_row.add(s_maggio);
	    v_row.add(s_giugno);
	    v_row.add(s_luglio);
	    v_row.add(s_agosto);
	    v_row.add(s_settembre);
	    v_row.add(s_ottobre);
	    v_row.add(s_novembre);
	    v_row.add(s_dicembre);
	    v_row.add(totale_riga);
	    
	    dtm.addRow(v_row);
	}
    }
    
    private String getSommaMeseCella(String s_cella, String s_val)
    {	
	s_cella = s_cella.trim();
	s_val = s_val.trim();
	
	if (s_cella.equals("") && s_val.equals(""))
	    return "";
	else if (s_cella.equals("") && !s_val.equals(""))
	    return s_val;
	else if (!s_cella.equals("") && s_val.equals(""))
	    return s_cella;
	else if (!s_cella.equals("") && !s_val.equals(""))
	{
	    int i_cella = Integer.parseInt(s_cella);
	    int i_val = Integer.parseInt(s_val);
	    
	    return Integer.toString(i_cella + i_val);
	}
	
	return "";
    }
    
    private int getSommaMesi(ArrayList<String> al_mesi)
    {
	int out = 0;
	
	for (String s : al_mesi)
	    if (!s.equals(""))
		out += Integer.parseInt(s);
	    
	return out;
    }
    
    private ArrayList<Integer> getPremi()
    {
	ArrayList<Integer> al_out = new ArrayList<>();
	
	for (PPG_ProdottoDatiPremio dato : al_dati_prod)
	    if (!al_out.contains(dato.getPremio()))
		al_out.add(dato.getPremio());
	
	Collections.sort(al_out);
	
	return al_out;
    }
    
    private ArrayList<Integer> getVectorIndexPremio(TreeMap<Integer, Vector> tm, int premio)
    {
	ArrayList<Integer> al_out = new ArrayList<>();
	
	for (Map.Entry<Integer, Vector> entry : tm.entrySet())
	{
	    Vector v = entry.getValue();
	    
	    if ((int)v.get(v.size() - 1) == premio)
		al_out.add(entry.getKey());
	}
	
	Collections.sort(al_out);
	
	return al_out;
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
	int i_codice_larghezza = 70;
	int i_nome_larghezza = 240;
	int i_mese_larghezza = 75;
	
	met.setLarghezzaColonna(jt_dati_polveri, i_codice_larghezza, "Codice");
	met.setLarghezzaColonna(jt_dati_polveri, i_nome_larghezza, "Nome");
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
	met.setLarghezzaColonna(jt_dati_polveri, i_mese_larghezza, "Totale");
	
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
        jLabel1 = new javax.swing.JLabel();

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
                "Codice", "Nome",
                "Gennaio", "Febbraio", "Marzo", "Aprile", "Maggio", "Giugno",
                "Luglio", "Agosto", "Settembre", "Ottobre", "Novembre", "Dicembre",
                "Totale"
            }
        )
        {
            public boolean isCellEditable(int row, int col)
            {
                return false;
            }
        }
    );
    jt_dati_polveri.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_dati_polveri.setRowHeight(40);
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

    jLabel1.setFont(new java.awt.Font("Verdana", 1, 18)); // NOI18N
    jLabel1.setText("Consumi prodotti premio");

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1330, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jl_anno)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jcb_year, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jLabel1))
                    .addGap(0, 0, Short.MAX_VALUE)))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jLabel1)
            .addGap(30, 30, 30)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jl_anno)
                .addComponent(jcb_year, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(18, 18, 18)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 525, Short.MAX_VALUE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jcb_yearItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_jcb_yearItemStateChanged
    {//GEN-HEADEREND:event_jcb_yearItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED)
        {
            al_dati_prod = new ArrayList<>();

            getDatiProdotti();
            getGiacenzeProdotto(Integer.parseInt(jcb_year.getSelectedItem().toString()));
            insertDatiTable();
        }
    }//GEN-LAST:event_jcb_yearItemStateChanged

    public static void main(String args[])
    {
	java.awt.EventQueue.invokeLater(new Runnable()
	{
	    public void run()
	    {
		PPG_ShowDataTablePremio ppg_sdt = new PPG_ShowDataTablePremio();
		
		ppg_sdt.run();
	    }
	});
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> jcb_year;
    private javax.swing.JLabel jl_anno;
    private javax.swing.JTable jt_dati_polveri;
    // End of variables declaration//GEN-END:variables

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private Metodi met = new Metodi();
    private ArrayList<PPG_ProdottoDatiPremio> al_dati_prod = new ArrayList<>();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private ArrayList<Integer> al_locked_col = new ArrayList<>();
}