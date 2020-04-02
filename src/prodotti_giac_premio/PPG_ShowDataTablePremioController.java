package prodotti_giac_premio;

import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import jfx_table_row.PPG_TableTRow;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

public class PPG_ShowDataTablePremioController implements Initializable
{
    private ArrayList<PPG_ProdottoDatiPremio> al_dati_prod = new ArrayList<>();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    
    @FXML
    private ComboBox<String> jcb_anno;
    @FXML
    private TableView<PPG_TableTRow> jt_view_data;
    @FXML
    private TableColumn<PPG_TableTRow, String> colCodice;
    @FXML
    private TableColumn<PPG_TableTRow, String> colNome;
    @FXML
    private TableColumn<PPG_TableTRow, String> colGennaio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colFebbraio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colMarzo;
    @FXML
    private TableColumn<PPG_TableTRow, String> colAprile;
    @FXML
    private TableColumn<PPG_TableTRow, String> colMaggio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colGiugno;
    @FXML
    private TableColumn<PPG_TableTRow, String> colLuglio;
    @FXML
    private TableColumn<PPG_TableTRow, String> colAgosto;
    @FXML
    private TableColumn<PPG_TableTRow, String> colSettembre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colOttobre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colNovembre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colDicembre;
    @FXML
    private TableColumn<PPG_TableTRow, String> colTotale;
    
    @Override
    public void initialize(URL url, ResourceBundle rb)
    {
	initTableView();
	getDatiProdotti();
	getGiacenzeProdottoLiquidi(getCurrentYear());
	getGiacenzeProdottoPolveri(getCurrentYear());
	insertDatiTable();
	setJCBAnno();
    }
    
    private void initTableView()
    {
	jt_view_data.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
	jt_view_data.getItems().clear();
	
	colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
	colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
	colGennaio.setCellValueFactory(new PropertyValueFactory<>("gennaio"));
	colFebbraio.setCellValueFactory(new PropertyValueFactory<>("febbraio"));    
	colMarzo.setCellValueFactory(new PropertyValueFactory<>("marzo"));    
	colAprile.setCellValueFactory(new PropertyValueFactory<>("aprile"));    
	colMaggio.setCellValueFactory(new PropertyValueFactory<>("maggio"));    
	colGiugno.setCellValueFactory(new PropertyValueFactory<>("giugno"));    
	colLuglio.setCellValueFactory(new PropertyValueFactory<>("luglio"));    
	colAgosto.setCellValueFactory(new PropertyValueFactory<>("agosto"));    
	colSettembre.setCellValueFactory(new PropertyValueFactory<>("settembre"));    
	colOttobre.setCellValueFactory(new PropertyValueFactory<>("ottobre"));    
	colNovembre.setCellValueFactory(new PropertyValueFactory<>("novembre"));    
	colDicembre.setCellValueFactory(new PropertyValueFactory<>("dicembre"));    
	colTotale.setCellValueFactory(new PropertyValueFactory<>("totale"));
    }
    
    private void setJCBAnno()
    {
	int min_year = 2018;
	int current_year = getCurrentYear();
	
	jcb_anno.getItems().clear();
	
	for (int i = min_year; i <= current_year; i++)
	    jcb_anno.getItems().add(Integer.toString(i));
	
	jcb_anno.getSelectionModel().select(Integer.toString(current_year));
    }
    
    private int getCurrentYear()
    {
	return Calendar.getInstance().get(Calendar.YEAR);
    }
    
    private int getCurrentMonth()
    {
	return Calendar.getInstance().get(Calendar.MONTH);
    }
    
    private int getMeseByData(String data)
    {
	String[] spl = data.split("-");
	
	return Integer.parseInt(spl[1]);
    }
    
    private void getDatiProdotti()
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT ap.codice, ap.nome, ap.stato_fisico, ap.premio "
		    + "FROM archivio_prodotti ap "
		    + "WHERE ap.uso = 't' "
		    + "AND ap.tipo = 'prodotto' "
		    + "AND ap.tipo NOT LIKE '%manutenzione%' "
		    + "AND ap.premio IS NOT NULL "
		    + "ORDER BY ap.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable)o;
		String nome = (String)ht.get("ap.nome");
		String codice = (String)ht.get("ap.codice");
		String stato_fisico = (String)ht.get("ap.stato_fisico");
		int premio = Integer.parseInt((String)ht.get("ap.premio"));
		PPG_ProdottoDatiPremio ppg_pd = new PPG_ProdottoDatiPremio();
		
		ppg_pd.setCodice(codice);
		ppg_pd.setNome(nome);
		ppg_pd.setStatoFisico(stato_fisico);
		ppg_pd.setPremio(premio);
		
		al_dati_prod.add(ppg_pd);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void getGiacenzeProdottoPolveri(int anno)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String s_in_prod = "";
	    
	    for (int i = 0; i < al_dati_prod.size(); i++)	    
		if (al_dati_prod.get(i).getStatoFisico().equals("polvere"))
		{
		    if (s_in_prod.isEmpty())
			s_in_prod = "'" + al_dati_prod.get(i).getCodice() + "'";
		    else
			s_in_prod += ",'" + al_dati_prod.get(i).getCodice() + "'";
		}	
	    
	    String sql_select = "SELECT id_prodotto, SUM(peso_lotto), "
		    + "CONCAT('" + anno + "-', EXTRACT(MONTH FROM data_inserimento), '-1') AS data_giac "
		    + "FROM prodotti_uso_cc "
		    + "WHERE id_prodotto IN (" + s_in_prod + ") "
		    + "AND data_inserimento >= '" + anno + "-01-01 00:00:00' "
		    + "AND data_inserimento <= '" + anno + "-12-31 23:59:59' "
		    + "GROUP BY id_prodotto, data_giac "
		    + "ORDER BY data_giac";
	    System.out.println(sql_select);
	    Vector v_par = new Vector();
	    
	    v_par.add("codice_prodotto");
	    v_par.add("qta");
	    v_par.add("data_giac");
	    
	    Vector v_res = con.getResult(sql_select, v_par);
	    
	    if (!v_res.isEmpty())	    
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String codice = (String)ht.get("codice_prodotto");
		    String s_data = (String)ht.get("data_giac");
		    Date d_data = sdf.parse(s_data);
		    int qta = Integer.parseInt((String)ht.get("qta"));
		    
		    if (isDataOk(d_data))
			for (PPG_ProdottoDatiPremio dato : al_dati_prod)
			    if (dato.getCodice().equals(codice))
				dato.addGiacenza(sdf.format(d_data), qta);
		}	    
	    
	    con.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	catch (ParseException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private boolean isDataOk(Date data_giac)
    {
	Calendar cal_data = Calendar.getInstance();
	
	cal_data.setTime(data_giac);
	
	if (cal_data.get(Calendar.YEAR) == getCurrentYear() && cal_data.get(Calendar.MONTH) == getCurrentMonth())
	    return false;
	
	return true;
    }
    
    private void getGiacenzeProdottoLiquidi(int anno)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String s_in_prod = "";
	    
	    for (int i = 0; i < al_dati_prod.size(); i++)	    
		if (al_dati_prod.get(i).getStatoFisico().equals("liquido"))
		{
		    if (s_in_prod.isEmpty())
			s_in_prod = "'" + al_dati_prod.get(i).getCodice() + "'";
		    else
			s_in_prod += ",'" + al_dati_prod.get(i).getCodice() + "'";
		}	    
	    
	    String sql_select = "SELECT codice_prodotto, data_giacenza, qta "
		    + "FROM prodotti_giacenza "
		    + "WHERE codice_prodotto IN (" + s_in_prod + ") "
		    + "AND data_giacenza >= '" + anno + "-01-01' "
		    + "AND data_giacenza <= '" + anno + "-12-31' "
		    + "ORDER BY data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    if (!v_res.isEmpty())	    
		for (Object o : v_res)
		{
		    Hashtable ht = (Hashtable)o;
		    String codice = (String)ht.get("codice_prodotto");
		    String s_data = (String)ht.get("data_giacenza");
		    Date d_data = sdf.parse(s_data);
		    int qta = Integer.parseInt((String)ht.get("qta"));
		    
		    if (isDataOk(d_data))
			for (PPG_ProdottoDatiPremio dato : al_dati_prod)
			    if (dato.getCodice().equals(codice))
			    {
				String s_data_start = getDataInizioMese(d_data);
				String s_data_end = getDataFineMese(d_data);
				String sql_select_aperti = "SELECT SUM(peso_lotto) "
					+ "FROM prodotti_uso_cc "
					+ "WHERE id_prodotto = '" + dato.getCodice() + "' "
					+ "AND data_inserimento >= '" + s_data_start + " 00:00:00' "
					+ "AND data_inserimento <= '" + s_data_end + " 23:59:59' "
					+ "GROUP BY id_prodotto";
				System.out.println(sql_select_aperti);
				Vector v_res_aperti = con.getResult(sql_select_aperti);
				int tot_aperti = 0;

				if (!v_res_aperti.isEmpty())
				{
				    Hashtable ht_arrivi = (Hashtable) v_res_aperti.get(0);

				    tot_aperti = Integer.parseInt((String) ht_arrivi.get("SUM(peso_lotto)"));
				}

				dato.addArrivo(sdf.format(d_data), tot_aperti);
				dato.addGiacenza(sdf.format(d_data), qta);			    
			    }			
		}	    
	    	    
	    con.close();
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	catch (ParseException ex)
	{
	    ex.printStackTrace();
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
    
    private Integer getGiacByMesePolveri(String mese, String codice)
    {
	Integer out = null;
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT SUM(peso_lotto) "
		    + "FROM prodotti_uso_cc "
		    + "WHERE id_prodotto = '" + codice + "' "
		    + "AND data_inserimento >= '" + mese + " 00:00:00' "
		    + "AND data_inserimento <= '" + getDataFineMese(sdf.parse(mese)) + " 23:59:59'";
	    Vector<Hashtable<String, String>> al_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    if (!al_res.isEmpty())
	    {
		Hashtable<String, String> tm_res = al_res.get(0);
		String qta = tm_res.get("SUM(peso_lotto)");
		
		if (qta != null)
		    out = Integer.parseInt(qta);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	catch (ParseException ex)
	{
	    ex.printStackTrace();
	}
	
	return out;
    }
    
    private Integer getGiacByMeseLiquidi(String mese, String codice)
    {
	Integer out = null;
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT SUM(qta) "
		    + "FROM prodotti_giacenza "
		    + "WHERE codice_prodotto = '" + codice + "' "
		    + "AND data_giacenza = '" + mese + "' ";
	    Vector<Hashtable<String, String>> al_res = con.getResult(sql_select);
	    
	    con.close();
	    
	    if (!al_res.isEmpty())
	    {
		Hashtable<String, String> tm_res = al_res.get(0);
		String qta = tm_res.get("SUM(qta)");
		
		if (qta != null)
		    out = Integer.parseInt(qta);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
	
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
		    for (Map.Entry<String, Integer> entry : tm_giac.entrySet())
		    {		    
			int mese = getMeseByData(entry.getKey());
			int giac_attuale = entry.getValue();
			
			v_row.set(mese + 1, giac_attuale + "");
		    }
		}
		else if (dato.getStatoFisico().equals("liquido"))
		{
		    TreeMap<String, Integer> tm_arrivi = dato.getTmArriviMese();
		    
		    for (Map.Entry<String, Integer> entry : tm_giac.entrySet())
		    {
			int mese = getMeseByData(entry.getKey());
			int arrivo = 0;
			
			if (tm_arrivi != null && !tm_arrivi.isEmpty() && tm_arrivi.get(entry.getKey()) != null)
			    arrivo = tm_arrivi.get(entry.getKey());
			
			int giac_attuale = entry.getValue();
			Integer giac_precedente = tm_giac.get(getPrecMonth(entry.getKey()));
			
			if (giac_precedente == null)
			    giac_precedente = getGiacByMeseLiquidi(getPrecMonth(entry.getKey()), dato.getCodice());
			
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
    
    private int getSommaMesi(ArrayList<String> al_mesi)
    {
	int out = 0;
	
	for (String s : al_mesi)
	    if (!s.equals(""))
		out += Integer.parseInt(s);
	    
	return out;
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
    
    private void insertDatiTable()
    {
	ArrayList<PPG_TableTRow> al_row = new ArrayList<>();
	TreeMap<Integer, Vector> tm_righe = composeTmRighe();
	ArrayList<Integer> al_premi = getPremi();
	TreeMap<Integer, ArrayList<Integer>> tm_premio2riga = new TreeMap<>();
	
	for (Integer i_premio : al_premi)
	    tm_premio2riga.put(i_premio, getVectorIndexPremio(tm_righe, i_premio));
	
	for (Map.Entry<Integer, ArrayList<Integer>> entry : tm_premio2riga.entrySet())
	{
	    ArrayList<Integer> al_indici_righe = entry.getValue();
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
			    s_codice += "\n" + s_codice_temp;
			
			if (!s_nome.contains(s_nome_temp))
			    s_nome += "\n" + s_nome_temp;
			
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
	    }
	    
	    PPG_TableTRow row = new PPG_TableTRow();
	    
	    row.setCodice(s_codice);
	    row.setNome(s_nome);
	    row.setGennaio(s_gennaio);
	    row.setFebbraio(s_febbraio);
	    row.setMarzo(s_marzo);
	    row.setAprile(s_aprile);
	    row.setMaggio(s_maggio);
	    row.setGiugno(s_giugno);
	    row.setLuglio(s_luglio);
	    row.setAgosto(s_agosto);
	    row.setSettembre(s_settembre);
	    row.setOttobre(s_ottobre);
	    row.setNovembre(s_novembre);
	    row.setDicembre(s_dicembre);
	    row.setTotale(Integer.toString(totale_riga));
	    
	    al_row.add(row);
	}
	
	jt_view_data.getItems().clear();
	
	ObservableList<PPG_TableTRow> data = FXCollections.observableArrayList(al_row);
	
	jt_view_data.setItems(data);
    }

    @FXML
    private void annoSelectionChange(ActionEvent event)
    {
	String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
	
	if (sel_anno == null)
	    return;
	
	 al_dati_prod = new ArrayList<>();

	getDatiProdotti();
	getGiacenzeProdottoLiquidi(Integer.parseInt(sel_anno));
	getGiacenzeProdottoPolveri(Integer.parseInt(sel_anno));
	insertDatiTable();
    }
}