package export_prodotti;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.Vector;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DateFunction;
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

public class EXP_SceltaExportController implements Initializable
{
    private DialogCreator dialogCreator = DialogCreator.getInstance();
    private DateFunction dateFunction = DateFunction.getInstance();
    private Metodi met = new Metodi();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private TreeMap<String, EXP_ProdottoInfo> hm_dati = new TreeMap<>();
    private String s_file_dest = "";
    private double d_divisione = 10.5;
    private String tipo = "";
    
    @FXML
    private DatePicker jdc_data_inizio;
    @FXML
    private DatePicker jdc_data_fine;
    @FXML
    private ComboBox<String> jcb_tipo;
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
	initCBox();
	
	String s_export_qta = "Export quantità prodotti utilizzata";
	String s_export_qta_lotto = "Export quantità prodotti utilizzata per lotti";
	String s_export_costo = "Export totale costo coloranti (classi tintoriali)";

	switch (tipo)
	{
	    case "Consumo":
		jl_titolo.setText(s_export_qta);
		jl_tipo.setVisible(true);
		jcb_tipo.setVisible(true);
		setDate();
		break;
	    case "Costo totale":
		jl_titolo.setText(s_export_costo);
		jl_tipo.setVisible(false);
		jcb_tipo.setVisible(false);
		setDate();
		break;
	    case "Consumo per lotto":
		jl_titolo.setText(s_export_qta_lotto);
		jl_tipo.setVisible(true);
		jcb_tipo.setVisible(true);
		setDateGiornaliere();
		break;
	}
    }

    private void initCBox()
    {
	jcb_tipo.getItems().clear();
	jcb_tipo.getItems().add("Coloranti");
	jcb_tipo.getItems().add("Prodotti");
	jcb_tipo.getItems().add("Coloranti e prodotti");
    }
    
    private void setDate()
    {
	Calendar cal = Calendar.getInstance();

	cal.set(Calendar.MONTH, cal.get(Calendar.MONTH) - 1);
	cal.set(Calendar.DAY_OF_MONTH, 1);
	
	jdc_data_inizio.setValue(cal.getTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
	
	cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
	
	jdc_data_fine.setValue(cal.getTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
    }

    private void setDateGiornaliere()
    {
	jdc_data_inizio.setValue(LocalDate.now());
	jdc_data_fine.setValue(LocalDate.now());
    }
    
    @FXML
    private void creaExportBtnClick(MouseEvent event)
    {
	hm_dati = new TreeMap<>();
	
	if (jdc_data_inizio.getValue() == null || jdc_data_fine.getValue() == null)
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "Date mancanti", 
		    "Inserire sia la data di inizio sia la data di fine", 
		    Alert.AlertType.WARNING);
	    
	    return;
	}
	
	LocalDate d_start = jdc_data_inizio.getValue();
	LocalDate d_end = jdc_data_fine.getValue();
	
	if (d_start.isAfter(d_end))
	{
	    dialogCreator.showAlertDialog("Attenzione", 
		    "La data di fine non può essere precedente alla data di inizio",
		    "", Alert.AlertType.WARNING);
	    
	    return;
	}
	
	String s_data_inizio = dateFunction.localDate2String(d_start, "yyyy-MM-dd");
	String s_data_fine = dateFunction.localDate2String(d_end, "yyyy-MM-dd");
	String s_tipo = jcb_tipo.getSelectionModel().getSelectedItem();

	switch (tipo)
	{
	    case "Consumo":
		getDati(s_data_inizio, s_data_fine, s_tipo);
		createExcel(s_data_inizio, s_data_fine, s_tipo);
		break;
	    case "Costo totale":
		EXP_CostoColoranti cc = new EXP_CostoColoranti(s_data_inizio, s_data_fine);

		cc.run();
		break;
	    case "Consumo per lotto":
		EXP_ProdottiQtaLotto pql = new EXP_ProdottiQtaLotto(s_data_inizio, s_data_fine, s_tipo);

		pql.run();
		break;
	}
    }

    private void getDati(String s_inizio, String s_fine, String s_tipo)
    {
	try
	{
	    ConnessionePG con = new ConnessionePG(dbTifas);
	    String sql_select_all = "SELECT ap.codice, ap.nome, f.nome, ap.tipo, ap.classe "
		    + "FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f "
		    + "WHERE ap.codice = ap2f.codice_prodotto "
		    + "AND ap2f.codice_fornitore = f.codice "
		    + "AND ap.uso = 't' "
		    + "AND ap.codice != 'temp' "
		    + "AND ap.tipo != 'manutenzione' ";

	    if (s_tipo.equals("Prodotti"))
		sql_select_all += "AND ap.tipo = 'prodotto' ";
	    else if (s_tipo.equals("Coloranti"))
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
		    + "AND pcc.data_inserimento <= '" + s_fine + " 23:59:59' "
		    + "AND pcc.id_prodotto IN " + s_id_prodotti + " "
		    + "GROUP BY pcc.id_prodotto, f.nome "
		    + "ORDER BY pcc.id_prodotto";
	    System.out.println(sql_select_qta);
	    Vector v_par = new Vector();

	    v_par.add("id_prodotto");
	    v_par.add("fornitore");
	    v_par.add("qta");

	    Vector v_res_qta = con.getResult(sql_select_qta, v_par);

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

		hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
	    }

	    for (Object o : v_res_qta)
	    {
		Hashtable ht = (Hashtable) o;
		String id_prodotto = (String) ht.get("id_prodotto");
		String fornitore = (String)ht.get("f.nome");
		Double d_qta = Double.parseDouble((String) ht.get("qta"));
		EXP_ProdottoInfo pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));

		if (d_qta != null && pi != null)
		{
		    pi.setQtaUsata(d_qta);
		    
		    if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
			hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
		}
	    }
	}
	catch (SQLException ex)
	{
	    ex.printStackTrace();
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

    private void createExcel(String s_inizio, String s_fine, String s_tipo_prod)
    {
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

	    if (qta_usata > 0.0)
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
}