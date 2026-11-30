package export_prodotti;

import export_prodotti.beans.ArriviFattureDDTMapKey;
import export_prodotti.beans.ArriviFattureDDTMapValue;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.input.MouseEvent;
import metodiFX.utils.DateFunction;
import metodiFX.utils.DialogCreator;
import metodiFX.utils.LoadingWindow;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import javax.swing.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EXP_ArriviFattureDDTController implements Initializable
{
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final NetLogger netLogger = NetLogger.getInstance();
	
	@FXML
	private ComboBox<String> jcb_tipo;
	@FXML
	private ComboBox<String> jcb_anno;
	@FXML
	private ComboBox<String> jcb_mese;
	@FXML
	private ComboBox<String> jcbTipoDate;
	@FXML
	private DatePicker jdcInizio;
	@FXML
	private DatePicker jdcFine;
	@FXML
	private Button jb_crea_export;
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		initView();
	}
	
	private void initView()
	{
		jcb_tipo.getItems().clear();
		jcb_mese.getItems().clear();
		jcb_anno.getItems().clear();
		jcbTipoDate.getItems().clear();
		
		jcbTipoDate.getItems().add("");
		jcbTipoDate.getItems().add("Per mese");
		jcbTipoDate.getItems().add("Per anno");
		jcbTipoDate.getItems().add("Personalizzato");
		
		jcb_tipo.getItems().add("Coloranti");
		jcb_tipo.getItems().add("Prodotti");
		jcb_tipo.getItems().add("Coloranti e prodotti");
		
		jcb_tipo.getSelectionModel().select("Coloranti e prodotti");
		
		setFiltriDate(null);
		
		
	}
	
	private int getMinAnnoDDT()
	{
		String sql_select = "SELECT MIN(ddt_data) " +
				"FROM prodotti_arrivo";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res == null || v_res.isEmpty())
				return 2020;
			
			return Integer.parseInt(v_res.get(0).get("MIN(ddt_data)").split("-")[0]);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getMinAnnoDDT in EXP_ArriviFattureDDTController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return 2020;
		}
	}
	
	private TreeMap<String, String> getDateFiltro(String anno, String mese)
	{
		TreeMap<String, String> tm_out = new TreeMap<>();
		
		if (mese == null || mese.isEmpty())
		{
			tm_out.put("inizio", anno + "-01-01");
			tm_out.put("fine", anno + "-12-31");
		}
		else
		{
			Calendar calendar = Calendar.getInstance();
			
			calendar.set(Calendar.YEAR, Integer.parseInt(anno));
			calendar.set(Calendar.MONTH, Integer.parseInt(mese) - 1);
			
			tm_out.put("inizio", anno + "-" + mese + "-01");
			
			if (!mese.equals("2"))
				tm_out.put("fine", anno + "-" + mese + "-" + calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
			else
				tm_out.put("fine", anno + "-02-28");
		}
		
		return tm_out;
	}
	
	@FXML
	private void creaExportBtnClick(MouseEvent me)
	{
		JFrame loadingWindow = new LoadingWindow().getInitWindow();
		Platform.runLater(() ->
		{
			String sel_tipo_date = jcbTipoDate.getSelectionModel().getSelectedItem();
			String sel_anno = jcb_anno.getSelectionModel().getSelectedItem();
			String sel_mese = jcb_mese.getSelectionModel().getSelectedItem();
			LocalDate ld_start = jdcInizio.getValue();
			LocalDate ld_end = jdcFine.getValue();
			String sel_tipo = jcb_tipo.getSelectionModel().getSelectedItem();
			
			if (sel_tipo_date == null || sel_tipo_date.isEmpty())
			{
				loadingWindow.dispose();
				DialogCreator.showAlertDialog("Attenzione",
						"Selezionare il tipo di date per la generazione dell'export",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			if (sel_tipo == null || sel_tipo.isEmpty())
			{
				loadingWindow.dispose();
				DialogCreator.showAlertDialog("Attenzione",
						"Tipo di export mancante",
						"", Alert.AlertType.WARNING);
				
				return;
			}
			
			switch (sel_tipo_date)
			{
				case "Per mese":
					if (sel_anno == null || sel_anno.isEmpty() || sel_mese == null || sel_mese.isEmpty())
					{
						loadingWindow.dispose();
						DialogCreator.showAlertDialog("Attenzione",
								"Anno o mese mancanti",
								"", Alert.AlertType.WARNING);
						
						return;
					}
					break;
				case "Per anno":
					if (sel_anno == null || sel_anno.isEmpty())
					{
						loadingWindow.dispose();
						DialogCreator.showAlertDialog("Attenzione",
								"Anno mancante",
								"", Alert.AlertType.WARNING);
						
						return;
					}
					break;
				case "Personalizzato":
					if (ld_start == null || ld_end == null)
					{
						loadingWindow.dispose();
						DialogCreator.showAlertDialog("Attenzione",
								"Data di inizio o di fine mancante",
								"", Alert.AlertType.WARNING);
						
						return;
					}
					
					if (ld_end.isBefore(ld_start))
					{
						loadingWindow.dispose();
						DialogCreator.showAlertDialog("Attenzione",
								"La data di inizio non può essere successiva a quella di fine",
								"", Alert.AlertType.WARNING);
						
						return;
					}
					break;
				default:
					loadingWindow.dispose();
					return;
			}
			
			creaExcel(getDati(sel_tipo_date, sel_anno, sel_mese, ld_start, ld_end, sel_tipo));
			
			loadingWindow.dispose();
		});
	}
	
	private TreeMap<ArriviFattureDDTMapKey, ArrayList<ArriviFattureDDTMapValue>> getDati(
			String tipo_date, String anno, String mese, LocalDate ld_inizio, LocalDate ld_fine, String tipo)
	{
		TreeMap<ArriviFattureDDTMapKey, ArrayList<ArriviFattureDDTMapValue>> tm_out = new TreeMap<>(
				Comparator.comparing(ArriviFattureDDTMapKey::getCodiceFornitore)
						.thenComparing(ArriviFattureDDTMapKey::getDataDDT)
						.thenComparing(ArriviFattureDDTMapKey::getNumeroDDT));
		
		String sql_select = "SELECT pa.ddt_data, pa.codice_fornitore, pa.ddt_numero, pi.codice_prodotto, SUM(pi.numero_lotti * pi.peso_lotto), " +
				"pi.prezzo, pi.id_arrivo, ap.nome, f.nome " +
				"FROM prodotti_arrivo pa, prodotti_in pi, archivio_prodotti2fornitore ap2f, archivio_prodotti ap, fornitore f " +
				"WHERE pa.codice_fornitore = pi.codice_fornitore " +
				"AND pa.id = pi.id_arrivo " +
				"AND pa.codice_fornitore = ap2f.codice_fornitore " +
				"AND pi.codice_fornitore = ap2f.codice_fornitore " +
				"AND pi.codice_prodotto = ap2f.codice_prodotto " +
				"AND pi.codice_prodotto = ap.codice " +
				"AND ap.codice = ap2f.codice_prodotto " +
				// MG  archivio_prodotti2fornitore   
				"AND f.codice = ap2f.codice_fornitore AND ap2f.attivo = 't' ";
		
		switch (tipo_date)
		{
			case "Per mese":
				TreeMap<String, String> tm_date_filtro = getDateFiltro(anno, mese);
		
				sql_select += "AND pa.ddt_data >= '" + tm_date_filtro.get("inizio") + "' " +
						"AND pa.ddt_data <= '" + tm_date_filtro.get("fine") + "' ";
				break;
			case "Per anno":
				TreeMap<String, String> tm_date_filtro_anno = getDateFiltro(anno, null);
				
				sql_select += "AND pa.ddt_data >= '" + tm_date_filtro_anno.get("inizio") + "' " +
						"AND pa.ddt_data <= '" + tm_date_filtro_anno.get("fine") + "' ";
				break;
			case "Personalizzato":
				sql_select += "AND pa.ddt_data >= '" + ld_inizio.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "' " +
						"AND pa.ddt_data <= '" + ld_fine.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "' ";
				break;
			default:
				break;
		}
		
		if (tipo.equals("Coloranti"))
			sql_select += "AND ap.tipo = 'colorante' ";
		else if (tipo.equals("Prodotti"))
			sql_select += "AND ap.tipo = 'prodotto' ";
		
		sql_select += "GROUP BY pa.ddt_data, pa.codice_fornitore, pa.ddt_numero, pi.codice_prodotto, pi.prezzo, pi.id_arrivo, ap.nome, f.nome " +
				"ORDER BY f.nome, pa.ddt_data, pa.ddt_numero, ap.nome";
		
		try
		{
		    ConnessionePG con = new ConnessionePG(dbTifas);
		    Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
		    con.close();
		    
		    if (v_res != null && !v_res.isEmpty())
		        for (Hashtable<String, String> ht_res : v_res)
		        {
			        ArriviFattureDDTMapKey map_key = new ArriviFattureDDTMapKey();
			        
			        map_key.setCodiceFornitore(ht_res.get("f.nome"));
			        map_key.setDataDDT(dateFunction.string2LocalDate(ht_res.get("pa.ddt_data")));
			        map_key.setNumeroDDT(ht_res.get("pa.ddt_numero"));
			        
			        ArrayList<ArriviFattureDDTMapValue> al_data = tm_out.getOrDefault(map_key, new ArrayList<>());
			        ArriviFattureDDTMapValue data = new ArriviFattureDDTMapValue();
			        
			        data.setCodiceProdotto(ht_res.get("pi.codice_prodotto"));
			        data.setNomeProdotto(ht_res.get("ap.nome"));
			        data.setPrezzo(Double.parseDouble(ht_res.get("pi.prezzo")));
			        data.setQta(met.approssimaDouble(
			        		Double.parseDouble(ht_res.get("SUM(pi.numero_lotti * pi.peso_lotto)")
							        .replace(",", ".")), 2));
			        
			        al_data.add(data);
			        tm_out.put(map_key, al_data);
		        }
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDati in EXP_ArriviFattureDDTController");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
		}
		
		return tm_out;
	}
	
	private void creaExcel(TreeMap<ArriviFattureDDTMapKey, ArrayList<ArriviFattureDDTMapValue>> tm_dati)
	{
		String output_file = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
				"\\export_fatture_" +  met.getCurrentTSconS()+ ".xlsx";
		
		try
		{
			XSSFWorkbook wb = new XSSFWorkbook();
			XSSFSheet sheet = wb.createSheet();
			
			sheet = creaIntestazione(wb, sheet);
			sheet = inserisciDati(wb, sheet, 1, tm_dati);
			
			for (int i = 0; i <= 7; i++)
				sheet.autoSizeColumn(i, true);
			
			FileOutputStream fos = new FileOutputStream(output_file);
			
			wb.write(fos);
			
			fos.close();
			
			new OpenDocument(new File(output_file));
		}
		catch (IOException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo creaExcel in EXP_ArriviFattureDDTController");
			netLogger.addExceptionLogString(LogType.IO_EXC, e, "");
		}
	}
	
	private XSSFCellStyle createStyle(XSSFWorkbook wb, boolean bold, HorizontalAlignment h_align)
	{
		XSSFFont font = wb.createFont();
		
		font.setBold(bold);
		
		XSSFCellStyle cs = wb.createCellStyle();
		
		cs.setFont(font);
		cs.setVerticalAlignment(VerticalAlignment.CENTER);
		cs.setAlignment(h_align);
		cs.setWrapText(true);
		
		return cs;
	}
	
	private XSSFSheet creaIntestazione(XSSFWorkbook wb, XSSFSheet sheet)
	{
		XSSFCellStyle cs_intestazione = createStyle(wb, true, HorizontalAlignment.CENTER);
		XSSFRow row = sheet.createRow(0);
		XSSFCell cell_fornitore = row.createCell(0);
		XSSFCell cell_data_bolla = row.createCell(1);
		XSSFCell cell_numero_bolla = row.createCell(2);
		XSSFCell cell_codice = row.createCell(3);
		XSSFCell cell_nome = row.createCell(4);
		XSSFCell cell_qta = row.createCell(5);
		XSSFCell cell_prezzo = row.createCell(6);
		XSSFCell cell_tot = row.createCell(7);
		XSSFCell cell_totale_fornitore = row.createCell(8);
		
		cell_fornitore.setCellValue("Fornitore");
		cell_data_bolla.setCellValue("Data bolla");
		cell_numero_bolla.setCellValue("N° bolla");
		cell_codice.setCellValue("Codice");
		cell_nome.setCellValue("Nome");
		cell_qta.setCellValue("Qta. (kg)");
		cell_prezzo.setCellValue("Prezzo (€/kg)");
		cell_tot.setCellValue("Totale (€)");
		cell_totale_fornitore.setCellValue("Totale fattura (€)");
		
		cell_fornitore.setCellStyle(cs_intestazione);
		cell_data_bolla.setCellStyle(cs_intestazione);
		cell_numero_bolla.setCellStyle(cs_intestazione);
		cell_codice.setCellStyle(cs_intestazione);
		cell_nome.setCellStyle(cs_intestazione);
		cell_qta.setCellStyle(cs_intestazione);
		cell_prezzo.setCellStyle(cs_intestazione);
		cell_tot.setCellStyle(cs_intestazione);
		cell_totale_fornitore.setCellStyle(cs_intestazione);
		
		return sheet;
	}
	
	private XSSFSheet inserisciDati(XSSFWorkbook wb, XSSFSheet sheet, int start_row, TreeMap<ArriviFattureDDTMapKey, ArrayList<ArriviFattureDDTMapValue>> tm_dati)
	{
		XSSFCellStyle cs_center = createStyle(wb, false, HorizontalAlignment.CENTER);
		XSSFCellStyle cs_left = createStyle(wb, false, HorizontalAlignment.LEFT);
		int i_row = start_row;
		TreeMap<String, TreeMap<String, Integer>> tm_fornitore2mr = new TreeMap<>();
		
		for (Map.Entry<ArriviFattureDDTMapKey, ArrayList<ArriviFattureDDTMapValue>> entry : tm_dati.entrySet())
		{
			int start_i_row = i_row;
			String fornitore = entry.getKey().getCodiceFornitore();
			String data_ddt =  dateFunction.localDate2String(entry.getKey().getDataDDT(), "yyyy-MM-dd");
			String numero_ddt = entry.getKey().getNumeroDDT();
			XSSFRow row = sheet.createRow(i_row);
			XSSFCell cell_fornitore = row.createCell(0);
			XSSFCell cell_data_bolla = row.createCell(1);
			XSSFCell cell_numero_bolla = row.createCell(2);
			XSSFCell cell_codice = row.createCell(3);
			XSSFCell cell_nome = row.createCell(4);
			XSSFCell cell_qta = row.createCell(5);
			XSSFCell cell_prezzo = row.createCell(6);
			XSSFCell cell_tot = row.createCell(7);
			XSSFCell cell_totale_fornitore = row.createCell(8);
			
			cell_fornitore.setCellValue(fornitore);
			cell_data_bolla.setCellValue(data_ddt);
			cell_numero_bolla.setCellValue(numero_ddt);
			
			ArriviFattureDDTMapValue data_value = entry.getValue().get(0);
			
			cell_codice.setCellValue(data_value.getCodiceProdotto());
			cell_nome.setCellValue(data_value.getNomeProdotto());
			cell_qta.setCellValue(data_value.getQta());
			cell_prezzo.setCellValue(data_value.getPrezzo());
			cell_tot.setCellFormula("F" + (i_row + 1) + " * G" + (i_row + 1));
			
			cell_fornitore.setCellStyle(cs_center);
			cell_data_bolla.setCellStyle(cs_center);
			cell_numero_bolla.setCellStyle(cs_center);
			cell_codice.setCellStyle(cs_center);
			cell_nome.setCellStyle(cs_left);
			cell_qta.setCellStyle(cs_center);
			cell_prezzo.setCellStyle(cs_center);
			cell_tot.setCellStyle(cs_center);
			cell_totale_fornitore.setCellStyle(cs_center);
			
			if (entry.getValue().size() > 1)
			{
				for (int i = 1; i < entry.getValue().size(); i++)
				{
					ArriviFattureDDTMapValue alValue = entry.getValue().get(i);
					XSSFRow r = sheet.createRow(i_row + i);
					XSSFCell c_codice = r.createCell(3);
					XSSFCell c_nome = r.createCell(4);
					XSSFCell c_qta = r.createCell(5);
					XSSFCell c_prezzo = r.createCell(6);
					XSSFCell c_tot = r.createCell(7);
					
					c_codice.setCellValue(alValue.getCodiceProdotto());
					c_nome.setCellValue(alValue.getNomeProdotto());
					c_qta.setCellValue(alValue.getQta());
					c_prezzo.setCellValue(alValue.getPrezzo());
					c_tot.setCellFormula("F" + (i_row + i + 1) + " * G" + (i_row + i + 1));
					
					c_codice.setCellStyle(cs_center);
					c_nome.setCellStyle(cs_left);
					c_qta.setCellStyle(cs_center);
					c_prezzo.setCellStyle(cs_center);
					c_tot.setCellStyle(cs_center);
				}
				
				i_row += entry.getValue().size() - 1;
			}
			
			i_row++;
			
			if (i_row == start_i_row)
			{
				cell_totale_fornitore.setCellFormula("SUM(H" + (start_i_row + 1) + ":H" + (start_i_row + 1) + ")");
				
				TreeMap<String, Integer> tm_mr = tm_fornitore2mr.get(fornitore);
				
				if (tm_mr == null)
				{
					tm_mr = new TreeMap<>();
					tm_mr.put("inizio", start_i_row);
				}
				
				tm_mr.put("fine", start_i_row);
				tm_fornitore2mr.put(fornitore, tm_mr);
				
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, start_i_row, 1, 1));
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, start_i_row, 2, 2));
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, start_i_row, 8, 8));
			}
			else
			{
				cell_totale_fornitore.setCellFormula("SUM(H" + (start_i_row + 1) + ":H" + i_row + ")");
				
				TreeMap<String, Integer> tm_mr = tm_fornitore2mr.get(fornitore);
				
				if (tm_mr == null)
				{
					tm_mr = new TreeMap<>();
					tm_mr.put("inizio", start_i_row);
				}
				
				tm_mr.put("fine", i_row - 1);
				tm_fornitore2mr.put(fornitore, tm_mr);
				
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, i_row - 1, 1, 1));
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, i_row - 1, 2, 2));
				sheet.addMergedRegion(new CellRangeAddress(start_i_row, i_row - 1, 8, 8));
			}
		}
		
		for (TreeMap<String, Integer> tm_mr : tm_fornitore2mr.values())
			sheet.addMergedRegion(new CellRangeAddress(tm_mr.get("inizio"), tm_mr.get("fine"), 0, 0));
		
		return sheet;
	}
	
	private void setFiltriDate(String tipo)
	{
		jcb_mese.getItems().clear();
		jcb_anno.getItems().clear();
		jdcInizio.setValue(null);
		jdcFine.setValue(null);
		
		if (tipo == null)
		{
			jcb_mese.setDisable(true);
			jcb_anno.setDisable(true);
			jdcInizio.setDisable(true);
			jdcFine.setDisable(true);
		}
		else
		{
			switch (tipo)
			{
				case "Per mese":
					jcb_anno.setDisable(false);
					jcb_mese.setDisable(false);
					jdcInizio.setDisable(true);
					jdcFine.setDisable(true);
					
					jcb_mese.getItems().add("");
					jcb_anno.getItems().add("");
					
					for (int i = 1; i <= 12; i++)
						jcb_mese.getItems().add(Integer.toString(i));
					
					for (int i = getMinAnnoDDT(); i <= Calendar.getInstance().get(Calendar.YEAR); i++)
						jcb_anno.getItems().add(Integer.toString(i));
					
					int current_month = Calendar.getInstance().get(Calendar.MONTH) + 1;
					
					if (current_month == 1)
					{
						int prec_anno = Calendar.getInstance().get(Calendar.YEAR) - 1;
						
						if (jcb_anno.getItems().contains(Integer.toString(prec_anno)))
						{
							jcb_mese.getSelectionModel().select("12");
							jcb_anno.getSelectionModel().select(Integer.toString(prec_anno));
						}
					}
					else
					{
						jcb_mese.getSelectionModel().select(Integer.toString(current_month - 1));
						jcb_anno.getSelectionModel().select(Integer.toString(Calendar.getInstance().get(Calendar.YEAR)));
					}
					break;
				case "Per anno":
					jcb_anno.setDisable(false);
					jcb_mese.setDisable(true);
					jdcInizio.setDisable(true);
					jdcFine.setDisable(true);
					
					jcb_anno.getItems().add("");
					
					for (int i = getMinAnnoDDT(); i <= Calendar.getInstance().get(Calendar.YEAR); i++)
						jcb_anno.getItems().add(Integer.toString(i));
					
					jcb_anno.getSelectionModel().select(Integer.toString(Calendar.getInstance().get(Calendar.YEAR)));
					break;
				case "Personalizzato":
					jcb_mese.setDisable(true);
					jcb_anno.setDisable(true);
					jdcInizio.setDisable(false);
					jdcFine.setDisable(false);
					break;
				default:
					jcb_mese.setDisable(true);
					jcb_anno.setDisable(true);
					jdcInizio.setDisable(true);
					jdcFine.setDisable(true);
					break;
			}
		}
	}
	
	@FXML
	private void jcbTipoDateItemChange(ActionEvent event)
	{
		String sel_item = jcbTipoDate.getSelectionModel().getSelectedItem();
		
		if (sel_item == null || sel_item.isEmpty())
		{
			setFiltriDate(null);
			
			return;
		}
		
		setFiltriDate(sel_item);
	}
}
