package export_prodotti;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.Vector;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DialogCreator;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFPrintSetup;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class EXP_SceltaExportMensileController implements Initializable
{
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private TreeMap<String, EXP_ProdottoInfo> hm_dati = new TreeMap<>();
    private String s_file_dest = "";
    private double d_divisione = 10.5;
    private String tipo = "";
    
    @FXML
    private ComboBox<String> jcb_tipo;
    @FXML
    private ComboBox<String> jcb_anno;
    @FXML
    private ComboBox<String> jcb_mese;
    @FXML
    private CheckBox jchek_all_year;
    @FXML
    private Button jb_crea_export;
    @FXML
    private Label jl_titolo;
    @FXML
    private Label jl_tipo;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) { }

    public void initView(String s_tipo)
    {
	tipo = s_tipo;
	setAnni();
	initCBox();
	
	String s_export_qta = "Export quantità prodotti utilizzata";

	switch (tipo)
	{
	    case "Consumo":
		jl_titolo.setText(s_export_qta);
		jl_tipo.setVisible(true);
		jcb_tipo.setVisible(true);
		break;
	    default:
		break;
	}
    }
    
    private void initCBox()
    {
	jcb_tipo.getItems().clear();
	jcb_mese.getItems().clear();
	
	jcb_tipo.getItems().add("Coloranti");
	jcb_tipo.getItems().add("Prodotti");
	jcb_tipo.getItems().add("Coloranti e prodotti");
	
	jcb_mese.getItems().add("");
	
	for (int i = 1; i <= 12; i++)
	    jcb_mese.getItems().add(Integer.toString(i));
    }
    
    private void setAnni()
    {
	Calendar cal = Calendar.getInstance();
	int anno_fine = cal.get(Calendar.YEAR);
	
	jcb_anno.getItems().add("");
	
	for (Integer i = 2016; i <= anno_fine; i++)
	    jcb_anno.getItems().add(i.toString());
    }
    
    @FXML
    private void jCheckAllYearClick(MouseEvent event)
    {
	if (jchek_all_year.isSelected())
	{
	    jcb_mese.getSelectionModel().select("");
	    jcb_mese.setDisable(true);
	}
	else
	    jcb_mese.setDisable(false);
    }

    @FXML
    private void creaExportBtnClick(MouseEvent event)
    {
	String s_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
	boolean all_year = jchek_all_year.isSelected();
	Integer anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());	
	Calendar c = Calendar.getInstance();
	
	switch (tipo)
	{
	    case "Consumo":
		if (!all_year)
		{
		    Integer mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
		    
		    if (anno == c.get(Calendar.YEAR) && mese == (c.get(Calendar.MONTH) + 1))
		    {
			dialogCreator.showAlertDialog("Attenzione", 
				"Non è possibile generare l'export dei consumi per il mese corrente", 
				"", Alert.AlertType.WARNING);

			break;
		    }
		}
		
		getDati(s_tipo);
		createExcel();
		break;
	    default:
		break;
	}
    }

    private void getDati(String s_tipo)
    {
	boolean all_year = jchek_all_year.isSelected();
	Integer anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
	String s_inizio = "";
	String s_fine = "";
	
	if (all_year)
	{
	    s_inizio = anno + "-01-01";
	    s_fine = (anno + 1) + "-01-01";
	}
	else
	{
	    Integer mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
	    
	    s_inizio = anno + "-" + mese + "-" + "1";
	    
	    if (mese == 12)
		s_fine = (anno + 1) + "-01-01";
	    else
		s_fine = anno + "-" + (mese + 1) + "-" + "1";
	}
	
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select_all = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap.classe, ap.stato_fisico "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.codice != 'temp' "
		    + "AND ap.tipo != 'manutenzione' ";

	    if (s_tipo.trim().equals("Prodotti"))
		sql_select_all += "AND ap.tipo = 'prodotto' ";
	    else if (s_tipo.trim().equals("Coloranti"))
		sql_select_all += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";

	    sql_select_all += "ORDER BY f.nome, ap.nome";
	    System.out.println(sql_select_all);

	    Vector v_res_prodotti = con.getResult(sql_select_all);

	    String s_id_prodotti = "(";

	    for (int i = 0; i < v_res_prodotti.size() - 1; i++)
	    {
		Hashtable ht = (Hashtable) v_res_prodotti.get(i);
		String codice = (String) ht.get("ap.codice");

		s_id_prodotti += "'" + codice + "',";
	    }

	    Hashtable ht_temp = (Hashtable) v_res_prodotti.get(v_res_prodotti.size() - 1);
	    String s_codice = (String) ht_temp.get("ap.codice");

	    s_id_prodotti += "'" + s_codice + "')";

	    String sql_select_qta = "SELECT pcc.id_prodotto, f.nome, SUM(pcc.peso_lotto) "
		    + "FROM prodotti_uso_cc pcc, fornitore f "
		    + "WHERE pcc.codice_fornitore = f.codice "
		    + "AND pcc.data_inserimento >= '" + s_inizio + " 00:00:00' "
		    + "AND pcc.data_inserimento <= '" + s_fine + " 00:00:00' "
		    + "AND pcc.id_prodotto IN " + s_id_prodotti + " "
		    + "GROUP BY pcc.id_prodotto, f.nome "
		    + "ORDER BY pcc.id_prodotto";
	    System.out.println(sql_select_qta);
	    Vector v_par = new Vector();
	    
	    hm_dati = new TreeMap<>();
	    v_par.add("id_prodotto");
	    v_par.add("fornitore");
	    v_par.add("qta");

	    Vector v_res_qta = con.getResult(sql_select_qta, v_par);

	    String sql_select_arrivi = "SELECT pi.codice_prodotto, f.nome, SUM(numero_lotti * peso_lotto) "
		    + "FROM prodotti_in pi, fornitore f "
		    + "WHERE pi.codice_fornitore = f.codice "
		    + "AND pi.data_arrivo >= '" + s_inizio + " 00:00:00' "
		    + "AND pi.data_arrivo <= '" + s_fine + " 00:00:00' "
		    + "AND pi.codice_prodotto IN " + s_id_prodotti + " "
		    + "GROUP BY pi.codice_prodotto, f.nome "
		    + "ORDER BY pi.codice_prodotto";
	    System.out.println(sql_select_arrivi);
	    Vector v_par_arrivi = new Vector();
	    
	    v_par_arrivi.add("id_prodotto");
	    v_par_arrivi.add("fornitore");
	    v_par_arrivi.add("qta");
	    
	    Vector v_res_arrivi = con.getResult(sql_select_arrivi, v_par_arrivi);
	    
	    con.close();

	    for (Object o : v_res_prodotti)
	    {
		Hashtable ht = (Hashtable) o;
		String codice = (String) ht.get("ap.codice");
		String nome = (String) ht.get("ap.nome");
		String fornitore = (String) ht.get("f.nome");
		String tipo = (String) ht.get("ap.tipo");
		String classe = (String) ht.get("ap.classe");
		EXP_ProdottoInfo pi = new EXP_ProdottoInfo();

		pi.setCodice(codice);
		pi.setNome(nome);
		pi.setFornitore(fornitore);
		pi.setTipo(tipo);
		pi.setClasse(classe);
		pi.setStatoFisico((String) ht.get("ap.stato_fisico"));

		hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
	    }

	    for (Object o : v_res_qta)
	    {
		Hashtable ht = (Hashtable) o;
		String id_prodotto = (String) ht.get("id_prodotto");
		String fornitore = (String)ht.get("fornitore");
		Double d_qta = Double.parseDouble((String) ht.get("qta"));
		EXP_ProdottoInfo pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));

		if (pi != null)
		{
		    pi.setQtaUsata(d_qta);
		    pi.setTotAperti(d_qta);
		    
		    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
			hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
		}
	    }

	    for (Object o : v_res_arrivi)
	    {
		Hashtable ht = (Hashtable) o;
		String id_prodotto = (String) ht.get("id_prodotto");
		String fornitore = (String)ht.get("fornitore");
		Double d_qta = Double.parseDouble((String) ht.get("qta"));
		EXP_ProdottoInfo pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));

		if (pi != null)
		{
		    pi.setTotArrivi(d_qta);
		    
		    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
			hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
		}
	    }

	    if (!all_year)
	    {
		Integer mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
		
		setGiacPremio(anno.toString(), mese.toString());
	    }
	    else
		setGiacPremioAnno(anno.toString());
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void setGiacPremioAnno(String anno)
    {
	String s_data = anno + "-12-01";
	String s_inizio = anno + "-01-01";
	String s_fine = anno + "-12-31";
	String prec_mese = (Integer.parseInt(anno) - 1) + "-12-01";
	HashMap<String, TreeMap<Date, Double>> hm_giac = new HashMap<>();
	HashMap<String, Double> hm_aperti = getApertoLiquidi(s_inizio, s_fine);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pg.codice_prodotto, f.nome, pg.data_giacenza, pg.qta "
		    + "FROM prodotti_giacenza pg, fornitore f "
		    + "WHERE pg.codice_fornitore = f.codice "
		    + "AND pg.data_giacenza IN ('" + s_data + "', '" + prec_mese + "') "
		    + "ORDER BY pg.data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pg.codice_prodotto");
		String fornitore = (String)ht.get("f.nome");
		Date data_giacenza = getDateFromString((String) ht.get("pg.data_giacenza"));
		double qta = Double.parseDouble((String) ht.get("pg.qta"));
		TreeMap<Date, Double> tm = hm_giac.getOrDefault(
			codice_prodotto + ";" + fornitore, new TreeMap<Date, Double>());

		tm.put(data_giacenza, qta);
		hm_giac.put(codice_prodotto + ";" + fornitore, tm);
	    }

	    for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	    {
		String codice = entry.getKey().split(";")[entry.getKey().split(";").length - 1].trim();
		String fornitore = entry.getKey().split(";")[0].trim();
		EXP_ProdottoInfo exp_pi = entry.getValue();

		if (hm_giac.containsKey(codice + ";" + fornitore))
		{
		    TreeMap<Date, Double> tm_temp = hm_giac.get(codice + ";" + fornitore);
		    double precedente = 0;
		    double corrente = 0;
		    int count = 0;

		    for (Map.Entry<Date, Double> entry_tm : tm_temp.entrySet())
		    {
			if (count == 0)
			    precedente = entry_tm.getValue();
			else
			    corrente = entry_tm.getValue();

			count++;
		    }

		    double giac = 0;

		    if (exp_pi.getStatoFisico().equals("polvere"))
			giac = exp_pi.getQtaUsata();
		    else if (exp_pi.getStatoFisico().equals("liquido"))
			giac = precedente - corrente + hm_aperti.getOrDefault(codice + ";" + fornitore, 0d);

		    exp_pi.setQtaUsata(giac);

		    hm_dati.replace(entry.getKey(), exp_pi);
		}
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private void setGiacPremio(String anno, String mese)
    {
	String s_data = anno + "-" + mese + "-01";
	String s_fine = "";
	
	if (mese.equals("12"))
	    s_fine = (Integer.parseInt(anno) + 1) + "-01-01";
	else
	    s_fine = anno + "-" + (Integer.parseInt(mese) + 1) + "-" + "1";
	
	String prec_mese = getPrecMese(anno, mese);
	HashMap<String, TreeMap<Date, Double>> hm_giac = new HashMap<>();
	HashMap<String, Double> hm_aperti = getApertoLiquidi(s_data, s_fine);

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pg.codice_prodotto, f.nome, pg.data_giacenza, pg.qta "
		    + "FROM prodotti_giacenza pg, fornitore f "
		    + "WHERE pg.codice_fornitore = f.codice "
		    + "AND pg.data_giacenza IN ('" + s_data + "', '" + prec_mese + "') "
		    + "ORDER BY pg.data_giacenza";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pg.codice_prodotto");
		String fornitore = (String)ht.get("f.nome");
		Date data_giacenza = getDateFromString((String) ht.get("pg.data_giacenza"));
		double qta = Double.parseDouble((String) ht.get("pg.qta"));
		TreeMap<Date, Double> tm = hm_giac.getOrDefault(
			codice_prodotto + ";" + fornitore, new TreeMap<Date, Double>());

		tm.put(data_giacenza, qta);
		hm_giac.put(codice_prodotto + ";" + fornitore, tm);
	    }

	    for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	    {
		String codice = entry.getKey().split(";")[entry.getKey().split(";").length - 1].trim();
		String fornitore = entry.getKey().split(";")[0].trim();
		EXP_ProdottoInfo exp_pi = entry.getValue();

		if (hm_giac.containsKey(codice + ";" + fornitore))
		{
		    TreeMap<Date, Double> tm_temp = hm_giac.get(codice + ";" + fornitore);
		    double precedente = 0;
		    double corrente = 0;
		    int count = 0;

		    for (Map.Entry<Date, Double> entry_tm : tm_temp.entrySet())
		    {
			if (count == 0)
			    precedente = entry_tm.getValue();
			else
			    corrente = entry_tm.getValue();

			count++;
		    }

		    double giac = 0;

		    if (exp_pi.getStatoFisico().equals("polvere"))
			giac = exp_pi.getQtaUsata();
		    else if (exp_pi.getStatoFisico().equals("liquido"))
			giac = precedente - corrente + hm_aperti.getOrDefault(codice + ";" + fornitore, 0d);

		    exp_pi.setQtaUsata(giac);

		    hm_dati.replace(entry.getKey(), exp_pi);
		}
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}
    }
    
    private HashMap<String, Double> getApertoLiquidi(String data_inizio, String data_fine)
    {
	HashMap<String, Double> out = new HashMap<>();

	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select = "SELECT pcc.id_prodotto, f.nome, SUM(pcc.peso_lotto) "
		    + "FROM prodotti_uso_cc pcc, fornitore f "
		    + "WHERE pcc.codice_fornitore = f.codice "
		    + "AND pcc.data_inserimento >= '" + data_inizio + "' "
		    + "AND pcc.data_inserimento < '" + data_fine + "' "
		    + "GROUP BY pcc.id_prodotto, f.nome";
	    System.out.println(sql_select);
	    Vector v_res = con.getResult(sql_select);

	    con.close();

	    for (Object o : v_res)
	    {
		Hashtable ht = (Hashtable) o;
		String codice_prodotto = (String) ht.get("pcc.id_prodotto");
		String fornitore = (String) ht.get("f.nome");
		double d_qta = 0;

		if (ht.get("SUM(pcc.peso_lotto)") != null)
		    d_qta = Double.parseDouble((String) ht.get("SUM(pcc.peso_lotto)"));

		out.put(codice_prodotto + ";" + fornitore, d_qta);
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
	}

	return out;
    }
    
    private String getPrecMese(String anno, String mese)
    {
	Calendar c = Calendar.getInstance();

	c.set(Calendar.YEAR, Integer.parseInt(anno));
	c.set(Calendar.MONTH, Integer.parseInt(mese) - 2);
	c.set(Calendar.DAY_OF_MONTH, 1);

	return new SimpleDateFormat("yyyy-MM-dd").format(c.getTime());
    }

    private Date getDateFromString(String data)
    {
	try
	{
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	    Date d_out = sdf.parse(data);

	    return d_out;
	}
	catch (ParseException ex)
	{
	    return null;
	}
    }

    private String getMapKeyByCode(String id_prodotto, String fornitore)
    {
	for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	{
	    EXP_ProdottoInfo pi = entry.getValue();

	    if (pi.getCodice().equals(id_prodotto) && pi.getFornitore().equals(fornitore))
		return entry.getKey();
	}

	return "";
    }

    private XSSFFont setFontIntestazione(XSSFWorkbook wb)
    {
	XSSFFont f = wb.createFont();

	f.setBold(true);

	return f;
    }

    private XSSFFont setFontDati(XSSFWorkbook wb)
    {
	XSSFFont f = wb.createFont();

	f.setBold(false);

	return f;
    }

    private XSSFCellStyle setStileIntestazione(XSSFWorkbook wb)
    {
	XSSFCellStyle cs = wb.createCellStyle();

	cs.setFont(setFontIntestazione(wb));
	cs.setWrapText(true);
	cs.setVerticalAlignment(VerticalAlignment.CENTER);
	cs.setAlignment(HorizontalAlignment.CENTER);

	return cs;
    }

    private XSSFCellStyle setStileDati(XSSFWorkbook wb)
    {
	XSSFCellStyle cs = wb.createCellStyle();

	cs.setFont(setFontDati(wb));
	cs.setWrapText(true);
	cs.setVerticalAlignment(VerticalAlignment.CENTER);
	cs.setAlignment(HorizontalAlignment.LEFT);

	return cs;
    }

    private void createExcel()
    {
	boolean all_year = jchek_all_year.isSelected();
	Integer anno = Integer.parseInt(jcb_anno.getSelectionModel().getSelectedItem());
	String s_inizio = "";
	String s_fine = "";
	
	if (all_year)
	{
	    s_inizio = anno + "-01-01";
	    s_fine = anno + "-12-31";
	}
	else
	{
	    Integer mese = Integer.parseInt(jcb_mese.getSelectionModel().getSelectedItem());
	    
	    s_inizio = anno + "-" + mese + "-" + "1";
	    
	    if (mese == 12)
		s_fine = (anno + 1) + "-01-01";
	    else
		s_fine = anno + "-" + (mese + 1) + "-" + "1";
	}
	
	int row_num = 0;
	XSSFWorkbook wb = new XSSFWorkbook();
	XSSFSheet sheet = wb.createSheet();
	XSSFCellStyle stile_intestazione = setStileIntestazione(wb);
	XSSFCellStyle stile_dati = setStileDati(wb);

	sheet.getPrintSetup().setLandscape(true);
	sheet.getPrintSetup().setPaperSize(XSSFPrintSetup.A4_PAPERSIZE);

	XSSFRow row = sheet.createRow(row_num);
	XSSFCell cell = row.createCell(0);

	cell.setCellValue("Periodo");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(1);
	cell.setCellValue("Dal " + s_inizio + " al " + s_fine);
	cell.setCellStyle(stile_intestazione);

	row_num++;
	row = sheet.createRow(row_num);

	cell = row.createCell(0);
	cell.setCellValue("Codice");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(1);
	cell.setCellValue("Nome");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(2);
	cell.setCellValue("Fornitore");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(3);
	cell.setCellValue("Tipo");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(4);
	cell.setCellValue("Classe");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(5);
	cell.setCellValue("Arrivi");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(6);
	cell.setCellValue("Aperti");
	cell.setCellStyle(stile_intestazione);

	cell = row.createCell(7);
	cell.setCellValue("Consumo");
	cell.setCellStyle(stile_intestazione);

	row_num++;

	for (Map.Entry<String, EXP_ProdottoInfo> entry : hm_dati.entrySet())
	{
	    EXP_ProdottoInfo pi = entry.getValue();
	    String s_codice = pi.getCodice();
	    String s_nome = pi.getNome();
	    String s_fornitore = pi.getFornitore();
	    String s_tipo = pi.getTipo();
	    String s_classe = pi.getClasse();
	    double qta_usata = met.approssimaDouble(pi.getQtaUsata(), 1);
	    double qta_arrivati = met.approssimaDouble(pi.getTotArrivi(), 1);
	    double qta_aperti = met.approssimaDouble(pi.getTotAperti(), 1);

	    if (qta_usata > 0.0 || qta_arrivati > 0.0 || qta_aperti > 0.0)
	    {
		row = sheet.createRow(row_num);

		cell = row.createCell(0);
		cell.setCellValue(s_codice);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(1);
		cell.setCellValue(s_nome);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(2);
		cell.setCellValue(s_fornitore);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(3);
		cell.setCellValue(s_tipo);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(4);
		cell.setCellValue(s_classe);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(5);
		cell.setCellValue(qta_arrivati);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(6);
		cell.setCellValue(qta_aperti);
		cell.setCellStyle(stile_dati);

		cell = row.createCell(7);
		cell.setCellValue(qta_usata);
		cell.setCellStyle(stile_dati);

		row_num++;
	    }
	}

	sheet.setColumnWidth(0, 2500);
	sheet.setColumnWidth(1, 10000);
	sheet.setColumnWidth(2, 6500);
	sheet.setColumnWidth(3, 4500);
	sheet.setColumnWidth(4, 3500);
	sheet.setColumnWidth(5, 5500);
	sheet.setColumnWidth(6, 5500);
	sheet.setColumnWidth(7, 5500);

	try
	{
	    s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath()
		    + "\\consumo_prodotti_" + met.getCurrentTSconS() + ".xlsx";
	    FileOutputStream fos = new FileOutputStream(s_file_dest);

	    wb.write(fos);

	    fos.close();

	    new OpenDocument(new File(s_file_dest));
	}
	catch (FileNotFoundException ex)
	{
	    ex.printStackTrace();
	}
	catch (IOException ex)
	{
	    ex.printStackTrace();
	}
    }
}