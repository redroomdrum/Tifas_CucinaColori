package prodotti_giac;

import sing.FornitoreSing;
import java.awt.Dimension;
import java.awt.event.ItemEvent;
import java.sql.SQLException;
import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.Vector;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.*;
import my.metodi.ConnessionePG;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class GIAC_ShowData_old extends javax.swing.JFrame
{
    public GIAC_ShowData_old()
    {
	initComponents();

	String s = MachineConfig.getInstanceData().getValoreByParametro("inserimento giacenza");

	if (s == null || s.equals("true") == false)
	{
	    jb_insert.setEnabled(false);
	    jb_insert.setVisible(false);
	}
    }

    public void run()
    {
	image_ok = new ImageIcon(getClass().getResource("/img/giac_ok.png"));
	image_err = new ImageIcon(getClass().getResource("/img/giac_no.png"));

	getMinPeriodo();
	getDatiGiacControllo();

	setTableStyle();
	met.centerFrame(this);
	this.setVisible(true);
    }

    private void getMinPeriodo()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT DISTINCT mese, anno "
		    + "FROM prodotti_controllo_giac "
		    + "ORDER BY anno, mese";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    if (!v_res.isEmpty())
	    {
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable) o;
		    int anno = Integer.parseInt((String) ht.get("anno"));
		    int mese = Integer.parseInt((String) ht.get("mese"));
		    ArrayList<String> al_mesi = tm_anno2mesi.getOrDefault(anno, new ArrayList<String>());

		    if (al_mesi.isEmpty())
			al_mesi.add("");

		    String str = getMonthNameByNumber(mese);

		    str = str.substring(0, 1).toUpperCase() + str.substring(1);

		    al_mesi.add(str);

		    tm_anno2mesi.put(anno, al_mesi);
		}

		Integer curr_month = getCurrentMonth();

		if (curr_month != null)
		{
		    String str = getMonthNameByNumber(curr_month);

		    str = str.substring(0, 1).toUpperCase() + str.substring(1);

		    ArrayList<String> al_mesi = tm_anno2mesi.getOrDefault(getCurrentYear(), new ArrayList<String>());
		    
		    if (!al_mesi.contains(str))
			al_mesi.add(str);

		    tm_anno2mesi.put(getCurrentYear(), al_mesi);
		}
	    }
	    else
	    {
		Integer curr_month = getCurrentMonth();

		if (curr_month != null)
		{
		    String str = getMonthNameByNumber(getCurrentMonth());

		    str = str.substring(0, 1).toUpperCase() + str.substring(1);

		    ArrayList<String> al_mesi = new ArrayList<>();

		    al_mesi.add("");
		    al_mesi.add(str);

		    tm_anno2mesi.put(getCurrentYear(), al_mesi);
		}
	    }

	    jcb_anno.addItem("");

	    for (int i_anno : tm_anno2mesi.keySet())
		jcb_anno.addItem(Integer.toString(i_anno));
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private String getMonthNameByNumber(int month)
    {
	return new DateFormatSymbols().getMonths()[month];
    }

    private void getDatiGiacControllo()
    {
	try
	{
	    tm_dati_controllo = new TreeMap<>();
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pcg.codice_prodotto, pcg.giac_controllo, "
		    + "pcg.giac_db, pcg.ts_controllo, pcg.mese, pcg.anno, ap.nome, "
		    + "f.nome, f.codice "
		    + "FROM prodotti_controllo_giac pcg, archivio_prodotti ap, "
		    + "archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE pcg.codice_prodotto = ap.codice "
		    + "AND pcg.codice_prodotto = ap2f.codice_prodotto "
		    + "AND ap.codice = ap2f.codice_prodotto "
		    + "AND pcg.codice_fornitore = ap2f.codice_fornitore "
		    + "AND pcg.giac_controllo IS NOT NULL "
		    + "AND pcg.giac_db IS NOT NULL";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pcg.codice_prodotto");
		int giac_controllo = Integer.parseInt((String) ht.get("pcg.giac_controllo"));
		int giac_db = Integer.parseInt((String) ht.get("pcg.giac_db"));
		String ts_controllo = (String) ht.get("pcg.ts_controllo");
		String nome = (String) ht.get("ap.nome");
		String fornitore = (String) ht.get("f.nome");
		int mese = Integer.parseInt((String) ht.get("pcg.mese"));
		int anno = Integer.parseInt((String) ht.get("pcg.anno"));
		String codice_fornitore = (String)ht.get("f.codice");
		GIAC_DatiControllo dc = new GIAC_DatiControllo();

		dc.setCodiceProdotto(codice_prodotto);
		dc.setGiacControllo(giac_controllo);
		dc.setGiacDB(giac_db);
		dc.setTsControllo(ts_controllo);
		dc.setMese(mese);
		dc.setAnno(anno);
		dc.setNomeProdotto(nome);
		dc.setFornitore(fornitore);

		ArrayList<GIAC_DatiControllo> al = tm_dati_controllo.getOrDefault(codice_prodotto + ";" + codice_fornitore, new ArrayList<GIAC_DatiControllo>());

		al.add(dc);

		tm_dati_controllo.put(codice_prodotto + ";" + codice_fornitore, al);
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }

    private int loadPreviousData(String inizio, String fine)
    {
	tm_prodotti = new TreeMap<>();
	int i_out = 0;
	System.out.println("loadPreviousData");
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sel_mese = jcb_mese.getSelectedItem().toString().trim();
	    String sel_anno = jcb_anno.getSelectedItem().toString().trim();
	    int month_number = getMonthNumberByName(sel_mese);
	    int year_number = Integer.parseInt(sel_anno);
	    String sql_select = "SELECT pcc.id_prodotto, ap.nome, f.nome, SUM(pcc.peso_lotto), pcg.ordine "
		    + "FROM prodotti_uso_cc pcc, archivio_prodotti ap, prodotti_magazzino pm, prodotti_controllo_giac pcg, fornitore f  "
		    + "WHERE pcc.id_prodotto = ap.codice "
		    + "AND pm.codice_prodotto = ap.codice "
		    + "AND pcg.codice_prodotto = ap.codice "
		    + "AND pcc.codice_fornitore = pm.codice_fornitore "
		    + "AND pm.codice_fornitore = pcg.codice_fornitore "
		    + "AND pcg.codice_fornitore = pcc.codice_fornitore "
		    + "AND f.codice = pcg.codice_fornitore "
		    + "AND f.codice = pcc.codice_fornitore "
		    + "AND f.codice = pm.codice_fornitore "
		    + "AND pcg.mese = " + month_number + " "
		    + "AND pcg.anno = " + year_number + " "
		    + "AND pcc.data_inserimento >= '" + inizio + "' "
		    + "AND pcc.data_inserimento <= '" + fine + "' "
		    + "AND ap.tipo = 'colorante' "
		    + "GROUP BY pcc.id_prodotto, ap.nome, f.nome, pcg.ordine "
		    + "ORDER BY pcg.ordine";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    i_out = v_res.size();

	    if (!v_res.isEmpty())
	    {
		for (int i = 0; i < v_res.size(); i++)
		{
		    Hashtable ht = (Hashtable) v_res.get(i);
		    String codice_prodotto = (String) ht.get("pcc.id_prodotto");
		    String nome = (String) ht.get("ap.nome");
		    String fornitore = (String) ht.get("f.nome");
		    int qta_usata = Integer.parseInt((String) ht.get("SUM(pcc.peso_lotto)"));
		    GIAC_DatiProdotto dp = new GIAC_DatiProdotto();

		    dp.setCodice(codice_prodotto);
		    dp.setNome(nome);
		    dp.setFornitore(fornitore);
		    dp.setQtaUsata(qta_usata);

		    tm_prodotti.put(i, dp);
		}
	    }
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}

	return i_out;
    }

    private GIAC_DatiProdotto getRandomProdotto(
	    Vector v_tot,
	    ArrayList<String> al_storico,
	    ArrayList<String> al_top_uso
    )
    {
	GIAC_DatiProdotto dp = new GIAC_DatiProdotto();
	boolean bOK = false;

	Random r = new Random();

	while (bOK == false)
	{
	    int randomNum = r.nextInt(v_tot.size() - 1);
	    Hashtable ht = (Hashtable) v_tot.get(randomNum);

	    String codice = ((String) ht.get("pcc.id_prodotto")) + ";" + ((String) ht.get("f.nome"));

	    if (al_storico.contains(codice) == false
		    && al_top_uso.contains(codice) == false)
	    {
		dp = getGiacFromCodice(codice, v_tot);
		al_storico.add(codice);
		bOK = true;
	    }
	}

	return dp;
    }

    private GIAC_DatiProdotto getGiacFromCodice(String cod, Vector v)
    {
	GIAC_DatiProdotto dp = new GIAC_DatiProdotto();

	for (int i = 0; i < v.size(); i++)
	{
	    Hashtable ht = (Hashtable) v.get(i);
	    String codice = ((String) ht.get("pcc.id_prodotto")) + ";" + ((String) ht.get("f.nome"));
	    
	    if (codice.equals(cod))
	    {
		dp.setCodice((String) ht.get("pcc.id_prodotto"));
		dp.setFornitore((String) ht.get("f.nome"));
		dp.setNome((String) ht.get("ap.nome"));
		dp.setQtaUsata(Integer.parseInt((String) ht.get("SUM(pcc.peso_lotto)")));
	    }
	}
	
	return dp;
    }

    private void getDatiProdotti(String inizio, String fine)
    {
	int dati_load_count = loadPreviousData(inizio, fine);
	int i_num_prodotti_top_giac = 10;
	int i_num_prodotti_rand = 10;

	if (dati_load_count == 0)
	{
	    tm_prodotti = new TreeMap<>();

	    try
	    {
		ConnessionePG con = new ConnessionePG(dbTifas);
		String sql_select_totale = "SELECT pcc.id_prodotto, ap.nome, f.nome, SUM(pcc.peso_lotto) "
			+ "FROM prodotti_uso_cc pcc, archivio_prodotti ap, prodotti_magazzino pm, fornitore f "
			+ "WHERE pcc.id_prodotto = ap.codice "
			+ "AND pm.codice_prodotto = ap.codice "
			+ "AND pm.codice_prodotto = pcc.id_prodotto "
			+ "AND pcc.codice_fornitore = f.codice "
			+ "AND pm.codice_fornitore = f.codice "
			+ "AND pcc.codice_fornitore = pm.codice_fornitore "
			+ "AND pcc.data_inserimento >= '" + inizio + "' "
			+ "AND pcc.data_inserimento <= '" + fine + "' "
			+ "AND ap.tipo = 'colorante' "
			+ "GROUP BY pcc.id_prodotto, ap.nome, f.nome "
			+ "ORDER BY sum(pcc.peso_lotto) DESC";

		String sql_select_ins = "SELECT pg.codice_prodotto, f.nome "
			+ "FROM prodotti_controllo_giac pg, fornitore f "
			+ "WHERE pg.codice_fornitore = f.codice "
			+ "AND ts_controllo > date('now') - interval '6 month' ";

		ArrayList<String> al_prodotti_storico = new ArrayList<>();
		ArrayList<String> al_prodotti_uso = new ArrayList<>();
		ArrayList<GIAC_DatiProdotto> al_prodotti_controllo = new ArrayList<>();

		Vector v_prodotti_storico = con.getResult(sql_select_ins);

		for (int i = 0; i < v_prodotti_storico.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_prodotti_storico.get(i);
		    String codice = ((String) ht_temp.get("pg.codice_prodotto")) + ";" + ((String) ht_temp.get("f.nome"));
		    al_prodotti_storico.add(codice);
		}

		Vector v_prodotti_totale = con.getResult(sql_select_totale);
		System.out.println(sql_select_totale);
		System.out.println(v_prodotti_totale);

		for (int i = 0; i < v_prodotti_totale.size(); i++)
		{
		    Hashtable ht_temp = (Hashtable) v_prodotti_totale.get(i);
		    String codice = ((String) ht_temp.get("pcc.id_prodotto")) + ";" + ((String) ht_temp.get("f.nome"));
		    
		    if (i < i_num_prodotti_top_giac)
		    {
			al_prodotti_storico.add(codice);
			al_prodotti_controllo.add(getGiacFromCodice(codice, v_prodotti_totale));
		    }
		}

		for (int i = 0; i < i_num_prodotti_rand; i++)
		{
		    System.out.println(v_prodotti_totale.size());
		    System.out.println(al_prodotti_storico);
		    System.out.println(al_prodotti_uso);

		    GIAC_DatiProdotto gc = getRandomProdotto(v_prodotti_totale, al_prodotti_storico,
			    al_prodotti_uso);
		    al_prodotti_controllo.add(gc);
		}

		ArrayList<TreeMap<String, String>> al_insert = new ArrayList<>();
		String table = "prodotti_controllo_giac";
		String sel_mese = jcb_mese.getSelectedItem().toString().trim();
		String sel_anno = jcb_anno.getSelectedItem().toString().trim();
		Integer year_number = Integer.parseInt(sel_anno);
		Integer month_number = getMonthNumberByName(sel_mese);
		Integer count = 0;
		
		for (GIAC_DatiProdotto item : al_prodotti_controllo)
		{
		    TreeMap<String, String> tm = new TreeMap<>();
		    tm.put("codice_prodotto", item.getCodice());
		    tm.put("anno", year_number.toString());
		    tm.put("mese", month_number.toString());
		    tm.put("ordine", count.toString());
		    try
		    {
			tm.put("codice_fornitore", FornitoreSing.getInstance().getFornitoreByNome(item.getFornitore()).getCodice());
		    }
		    catch (NullPointerException ex)
		    {
			System.err.println(" ERR " + item.getFornitore() + " " + item.getCodice());
		    }
		    
		    al_insert.add(tm);
		    tm_prodotti.put(count, item);
		    count++;
		}
		
		con.insertAl(al_insert, table);
		con.close();
	    }
	    catch (SQLException ex)
	    {
		System.err.println(ex.getMessage());
	    }
	}
    }

    private void fillTable()
    {
	DefaultTableModel dtm = (DefaultTableModel) jt_dati_giac.getModel();
	al_locked_cell = new ArrayList<>();
	al_row_compiled = new ArrayList<>();

	int i = 0;

	for (Map.Entry<Integer, GIAC_DatiProdotto> entry : tm_prodotti.entrySet())
	{
	    GIAC_DatiProdotto dp = entry.getValue();
	    Vector v_row = new Vector();

	    v_row.add(dp.getCodice());
	    v_row.add(dp.getNome());
	    v_row.add(dp.getFornitore());

	    ArrayList<GIAC_DatiControllo> al = tm_dati_controllo.getOrDefault(dp.getCodice() + ";" +
		    FornitoreSing.getInstance().getFornitoreByNome(dp.getFornitore()).getCodice(), new ArrayList<GIAC_DatiControllo>());

	    if (al.size() > 0)
	    {
		boolean trovato = false;
		boolean giac_ok = false;

		for (GIAC_DatiControllo dc : al)
		    if (isDataOk(dc.getTsControllo()))
		    {
			v_row.add(dc.getGiacControllo());
			v_row.add(dc.getGiacDB());
			trovato = true;
			al_locked_cell.add(i + ";3");
			al_row_compiled.add(i);

			if (dc.getGiacControllo() == dc.getGiacDB())
			    giac_ok = true;

			break;
		    }

		if (!trovato)
		{
		    v_row.add("");
		    v_row.add("");
		}

		dtm.addRow(v_row);

		if (trovato)
		{
		    if (giac_ok)
			jt_dati_giac.setValueAt(image_ok, dtm.getRowCount() - 1, 5);
		    else
			jt_dati_giac.setValueAt(image_err, dtm.getRowCount() - 1, 5);
		}
	    }
	    else
	    {
		v_row.add("");
		v_row.add("");
		dtm.addRow(v_row);
	    }

	    i++;
	}

	Integer current_month = getCurrentMonth();
	String sel_mese = jcb_mese.getSelectedItem().toString().trim();
	int month_number = getMonthNumberByName(sel_mese);
	int current_year = getCurrentYear();
	String sel_year = jcb_anno.getSelectedItem().toString().trim();
	int i_sel_anno = Integer.parseInt(sel_year);

	if (current_month != null && (current_month != month_number || current_year != i_sel_anno))
	    for (int j = 0; j < dtm.getRowCount(); j++)
		al_locked_cell.add(j + ";3");
	
	setTableStyle();
    }

    private boolean isDataOk(String data_check)
    {
	String sel_mese = jcb_mese.getSelectedItem().toString().trim();
	String sel_anno = jcb_anno.getSelectedItem().toString().trim();
	int current_year = Integer.parseInt(sel_anno);

	if (!sel_mese.equals("") && !sel_anno.equals(""))
	{
	    String s_start_date = "";
	    String s_end_date = "";

	    int month_number = getMonthNumberByName(sel_mese);
	    String s_mese = "";

	    if (month_number + 1 < 10)
		s_mese = "0" + (month_number + 1);
	    else
		s_mese = Integer.toString(month_number + 1);

	    s_start_date = current_year + "-" + s_mese + "-01 00:00:00";
	    s_end_date = current_year + "-" + s_mese + "-" + getLastMonthDay(current_year, month_number) + " 23:59:59";

	    try
	    {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date d_start = sdf.parse(s_start_date);
		Date d_end = sdf.parse(s_end_date);
		Date d_check = sdf.parse(data_check);

		if (d_check.getTime() >= d_start.getTime() && d_check.getTime() <= d_end.getTime())
		    return true;

		return false;
	    }
	    catch (ParseException ex)
	    {
		return false;
	    }
	}

	return false;
    }

    private int getCurrentYear()
    {
	Calendar c = Calendar.getInstance();

	return c.get(Calendar.YEAR);
    }

    private int getMonthNumberByName(String month_name)
    {
	try
	{
	    Date d = new SimpleDateFormat("MMMM", Locale.ITALIAN).parse(month_name);
	    Calendar c = Calendar.getInstance();

	    c.setTime(d);

	    return c.get(Calendar.MONTH);
	}
	catch (ParseException ex)
	{
	    System.err.println(ex.getMessage());
	}

	return -1;
    }

    private int getLastMonthDay(int year, int month)
    {
	Calendar c = Calendar.getInstance();

	c.set(Calendar.DAY_OF_MONTH, 1);
	c.set(Calendar.YEAR, year);
	c.set(Calendar.MONTH, month);
	c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DATE));

	return c.get(Calendar.DAY_OF_MONTH);
    }

    private Integer getCurrentMonth()
    {
	if (Calendar.getInstance().get(Calendar.DAY_OF_MONTH) > 10)
	    return Calendar.getInstance().get(Calendar.MONTH);

	return null;
    }

    private void removeTableRows()
    {
	DefaultTableModel dm = (DefaultTableModel) jt_dati_giac.getModel();
	int rowCount = dm.getRowCount();

	for (int i = rowCount - 1; i >= 0; i--)
	    dm.removeRow(i);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jcb_mese = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jt_dati_giac = new javax.swing.JTable();
        jb_insert = new javax.swing.JButton();
        jcb_anno = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(836, 675));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jLabel1.setText("Controllo giacenza");

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 13)); // NOI18N
        jLabel2.setText("Mese:");

        jcb_mese.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jcb_mese.addItemListener(new java.awt.event.ItemListener()
        {
            public void itemStateChanged(java.awt.event.ItemEvent evt)
            {
                jcb_meseItemStateChanged(evt);
            }
        });

        jt_dati_giac.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_dati_giac.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
            },
            new String []
            {
                "Codice", "Nome", "Fornitore",
                "<html><center>Giacenza<br/>effettiva</center></html>",
                "<html><center>Giacenza<br/>database</center></html>",
                "Corretto"
            }
        )
        {
            public boolean isCellEditable(int row, int col)
            {
                String key = row + ";" + col;
                if (!al_locked_cell.contains(key) && col != 0 && col != 1 && col != 2 && col != 4 && col != 5) return true;

                return false;
            }
            public Class<?> getColumnClass(int column)
            {
                switch (column)
                {
                    case 5: return ImageIcon.class;
                    default: return String.class;
                }
            }
        }
    );
    jt_dati_giac.setRowHeight(30);
    jScrollPane1.setViewportView(jt_dati_giac);

    jb_insert.setFont(new java.awt.Font("Verdana", 1, 12)); // NOI18N
    jb_insert.setText("INSERISCI");
    jb_insert.addMouseListener(new java.awt.event.MouseAdapter()
    {
        public void mousePressed(java.awt.event.MouseEvent evt)
        {
            jb_insertMousePressed(evt);
        }
    });

    jcb_anno.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
    jcb_anno.addItemListener(new java.awt.event.ItemListener()
    {
        public void itemStateChanged(java.awt.event.ItemEvent evt)
        {
            jcb_annoItemStateChanged(evt);
        }
    });

    jLabel3.setFont(new java.awt.Font("Verdana", 0, 13)); // NOI18N
    jLabel3.setText("Anno:");

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 816, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                            .addComponent(jLabel3)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jcb_anno, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(jLabel1))
                    .addGap(18, 18, 18)
                    .addComponent(jLabel2)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(jcb_mese, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jb_insert, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jLabel1)
            .addGap(18, 18, 18)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jcb_mese)
                        .addComponent(jb_insert))
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jcb_anno)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addGap(18, 18, 18)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 574, Short.MAX_VALUE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jcb_meseItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_jcb_meseItemStateChanged
    {//GEN-HEADEREND:event_jcb_meseItemStateChanged
	if (evt.getStateChange() == ItemEvent.SELECTED)
	{
	    removeTableRows();

	    String sel_current_year = jcb_anno.getSelectedItem().toString().trim();
	    String sel_mese = jcb_mese.getSelectedItem().toString().trim();

	    if (!sel_mese.equals("") && !sel_current_year.equals(""))
	    {
		int month_number = getMonthNumberByName(sel_mese);
		int current_year = Integer.parseInt(sel_current_year);

		Calendar cal_end = Calendar.getInstance();
		cal_end.set(Calendar.YEAR, current_year);
		cal_end.set(Calendar.MONTH, month_number);

		Calendar cal_start = (Calendar) cal_end.clone();
		cal_start.add(Calendar.MONTH, -12);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		start_date = sdf.format(cal_start.getTime());
		end_date = sdf.format(cal_end.getTime());

		System.out.println("controllo1");
		getDatiGiacControllo();
		System.out.println("controllo2");
		getDatiProdotti(start_date, end_date);
		System.out.println("controllo3");
		fillTable();
	    }
	}
    }//GEN-LAST:event_jcb_meseItemStateChanged

    private void jb_insertMousePressed(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jb_insertMousePressed
    {//GEN-HEADEREND:event_jb_insertMousePressed
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sel_mese = jcb_mese.getSelectedItem().toString().trim();
	    int month_number = getMonthNumberByName(sel_mese);
	    String sel_anno = jcb_anno.getSelectedItem().toString().trim();
	    int year_number = Integer.parseInt(sel_anno);

	    for (int i = 0; i < jt_dati_giac.getRowCount(); i++)
	    {
		if (jt_dati_giac.getValueAt(i, 3) != null)
		{
		    String val_giac = jt_dati_giac.getValueAt(i, 3).toString();
		    int giac_controllo = 0;

		    if (!val_giac.equals("") && !al_row_compiled.contains(i))
		    {
			try
			{
			    giac_controllo = Integer.parseInt(val_giac);
			}
			catch (NumberFormatException ex)
			{
			    JOptionPane.showMessageDialog(this,
				    "Inserire solo numeri nella colonna delle giacenze",
				    "Attenzione",
				    JOptionPane.WARNING_MESSAGE);

			    break;
			}

			int giac_attuale = getGiacenzaAttuale(jt_dati_giac.getValueAt(i, 0).toString(), 
				FornitoreSing.getInstance().getFornitoreByNome(jt_dati_giac.getValueAt(i, 2).toString()).getCodice());

			if (giac_attuale == 0)
			{
			    JOptionPane.showMessageDialog(this,
				    "Il colorante con codice " + jt_dati_giac.getValueAt(i, 0).toString() + " "
				    + "risulta non essere presente in magazzino",
				    "Attenzione",
				    JOptionPane.WARNING_MESSAGE);

			    break;
			}
			else
			{
			    String sql_update = "UPDATE prodotti_controllo_giac "
				    + "SET giac_controllo = " + giac_controllo + ", "
				    + "giac_db = " + giac_attuale + " "
				    + "WHERE codice_prodotto = '" + jt_dati_giac.getValueAt(i, 0).toString() + "' "
				    + "AND codice_fornitore = '" + FornitoreSing.getInstance().getFornitoreByNome(jt_dati_giac.getValueAt(i, 2).toString()).getCodice() + "' "
				    + "AND mese = " + month_number + " "
				    + "AND anno = " + year_number;

			    con.update(sql_update);
			}
		    }
		}
	    }

	    con.close();

	    int currente_sel = jcb_mese.getSelectedIndex();

	    jcb_mese.setSelectedIndex(0);
	    jcb_mese.setSelectedIndex(currente_sel);
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	}
    }//GEN-LAST:event_jb_insertMousePressed

    private void jcb_annoItemStateChanged(java.awt.event.ItemEvent evt)//GEN-FIRST:event_jcb_annoItemStateChanged
    {//GEN-HEADEREND:event_jcb_annoItemStateChanged
	if (evt.getStateChange() == ItemEvent.SELECTED)
	{
	    String sel_anno = jcb_anno.getSelectedItem().toString();

	    jcb_mese.removeAllItems();

	    if (!sel_anno.equals(""))
	    {
		ArrayList<String> al_mesi = tm_anno2mesi.get(Integer.parseInt(sel_anno));

		for (String s : al_mesi)
		    jcb_mese.addItem(s);

		jcb_mese.setSelectedIndex(0);
	    }
	}
    }//GEN-LAST:event_jcb_annoItemStateChanged

    private int getGiacenzaAttuale(String codice_prodotto, String codice_fornitore)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT SUM(peso_lotto * numero_lotti) "
		    + "FROM prodotti_magazzino "
		    + "WHERE codice_prodotto = '" + codice_prodotto + "' "
		    + "AND codice_fornitore = '" + codice_fornitore + "' "
		    + "GROUP BY codice_prodotto";
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    if (v_res.isEmpty())
		return 0;
	    
	    Hashtable ht = (Hashtable) v_res.get(0);

	    return Integer.parseInt((String) ht.get("SUM(peso_lotto * numero_lotti)"));
	}
	catch (SQLException ex)
	{
	    System.err.println(ex.getMessage());
	    return 0;
	}
    }

    private void setTableStyle()
    {
	ArrayList<Integer> al_center = new ArrayList<>();

	al_center.add(0);

	met.centerTextInCol(jt_dati_giac, al_center);

	int dim_col_codice = 80;
	int dim_col_nome = 300;
	int dim_col_fornitore = 200;
	int dim_col_giac = 80;
	int dim_col_check = 70;

	met.setLarghezzaColonna(jt_dati_giac, dim_col_codice, "Codice");
	met.setLarghezzaColonna(jt_dati_giac, dim_col_nome, "Nome");
	met.setLarghezzaColonna(jt_dati_giac, dim_col_fornitore, "Fornitore");
	met.setLarghezzaColonna(jt_dati_giac, dim_col_giac, "<html><center>Giacenza<br/>effettiva</center></html>");
	met.setLarghezzaColonna(jt_dati_giac, dim_col_giac, "<html><center>Giacenza<br/>database</center></html>");
	met.setLarghezzaColonna(jt_dati_giac, dim_col_check, "Corretto");

	jt_dati_giac.getTableHeader().setPreferredSize(new Dimension(jt_dati_giac.getTableHeader().getWidth(), 35));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton jb_insert;
    private javax.swing.JComboBox<String> jcb_anno;
    private javax.swing.JComboBox<String> jcb_mese;
    private javax.swing.JTable jt_dati_giac;
    // End of variables declaration//GEN-END:variables

    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private TreeMap<String, ArrayList<GIAC_DatiControllo>> tm_dati_controllo = new TreeMap<>();
    private TreeMap<Integer, GIAC_DatiProdotto> tm_prodotti = new TreeMap<>();
    private TreeMap<Integer, ArrayList<String>> tm_anno2mesi = new TreeMap<>();
    private ArrayList<String> al_locked_cell = new ArrayList<>();
    private String start_date = "";
    private String end_date = "";
    private ImageIcon image_ok = null;
    private ImageIcon image_err = null;
    private ArrayList<Integer> al_row_compiled = new ArrayList<>();
}
