package export_prodotti;

import device.utils.CustomLogger;
import export_prodotti.beans.EXP_ProdottoInfoLotto;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * @author t.bernasconi
 */
public class EXP_ProdottiQtaLotto
{
	private final TreeMap<String, EXP_ProdottoInfoLotto> hm_dati = new TreeMap<>();
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String data_inizio = "";
	private String data_fine = "";
	private String s_tipo = "";
	private String s_file_dest = "";
	
	public EXP_ProdottiQtaLotto(String data_start, String data_end, String s_tipo)
	{
		data_inizio = data_start;
		data_fine = data_end;
		this.s_tipo = s_tipo;
	}
	
	public void run()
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
					+ "AND ap.tipo NOT IN ('manutenzione', 'generale') ";
			
			if (s_tipo.equals("Prodotti"))
				sql_select_all += "AND ap.tipo = 'prodotto' ";
			else if (s_tipo.equals("Coloranti"))
				sql_select_all += "AND (ap.tipo = 'colorante' OR ap.tipo = 'ottico') ";
			
			sql_select_all += "ORDER BY f.nome, ap.nome";
			
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select_all);
			String s_id_prodotti = "(";
			
			for (int i = 0; i < al_res.size() - 1; i++)
				s_id_prodotti += "'" + al_res.get(i).get("ap.codice") + "',";
			
			String s_codice = al_res.get(al_res.size() - 1).get("ap.codice");
			
			s_id_prodotti += "'" + s_codice + "')";
			
			String sql_select_qta = "SELECT pcc.id_prodotto, f.nome, pcc.lotto, SUM(pcc.peso_lotto) "
					+ "FROM prodotti_uso_cc pcc, fornitore f "
					+ "WHERE pcc.codice_fornitore = f.codice "
					+ "AND pcc.data_inserimento >= '" + data_inizio + " 00:00:00' "
					+ "AND pcc.data_inserimento <= '" + data_fine + " 23:59:59' "
					+ "AND pcc.id_prodotto IN " + s_id_prodotti + " "
					+ "GROUP BY pcc.id_prodotto, f.nome, pcc.lotto "
					+ "ORDER BY pcc.id_prodotto, pcc.lotto";
			System.out.println(sql_select_qta);
			Vector<String> v_par = new Vector<>();
			
			v_par.add("id_prodotto");
			v_par.add("fornitore");
			v_par.add("lotto");
			v_par.add("qta");
			
			Vector<Hashtable<String, String>> v_res_qta = con.getResult(sql_select_qta, v_par);
			
			con.close();
			
			for (TreeMap<String, String> tm_res : al_res)
			{
				String codice = tm_res.get("ap.codice");
				String nome = tm_res.get("ap.nome");
				String fornitore = tm_res.get("f.nome");
				EXP_ProdottoInfoLotto pi = new EXP_ProdottoInfoLotto();
				
				pi.setCodice(tm_res.get("ap.codice"));
				pi.setNome(tm_res.get("ap.nome"));
				pi.setFornitore(tm_res.get("f.nome"));
				pi.setTipo(tm_res.get("ap.tipo"));
				pi.setClasse(tm_res.get("ap.classe"));
				
				hm_dati.put(fornitore + ";" + nome + ";" + codice, pi);
			}
			
			for (Hashtable<String, String> ht : v_res_qta)
			{
				String id_prodotto = ht.get("id_prodotto");
				String fornitore = ht.get("fornitore");
				String lotto = ht.get("lotto");
				EXP_ProdottoInfoLotto pi = hm_dati.get(getMapKeyByCode(id_prodotto, fornitore));
				
				if (ht.get("qta") != null && pi != null)
				{
					Double d_qta = Double.parseDouble(ht.get("qta").replace(",", "."));
					pi.addLottoQta(lotto, met.approssimaDouble(d_qta, 2));
					
					if (hm_dati.containsKey(getMapKeyByCode(id_prodotto, fornitore)))
						hm_dati.replace(getMapKeyByCode(id_prodotto, fornitore), pi);
				}
			}
			
			createExcel();
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(ex,"");
		}
	}
	
	private String getMapKeyByCode(String id_prodotto, String fornitore)
	{
		for (Map.Entry<String, EXP_ProdottoInfoLotto> entry : hm_dati.entrySet())
		{
			EXP_ProdottoInfoLotto pi = entry.getValue();
			
			if (pi.getCodice().equals(id_prodotto) && pi.getFornitore().equals(fornitore))
				return entry.getKey();
		}
		
		return "";
	}
	
	private void createExcel()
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
		cell.setCellValue("Dal " + data_inizio + " al " + data_fine);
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
		cell.setCellValue("Lotto");
		cell.setCellStyle(stile_intestazione);
		
		cell = row.createCell(6);
		cell.setCellValue("Consumo");
		cell.setCellStyle(stile_intestazione);
		
		row_num++;
		
		for (Map.Entry<String, EXP_ProdottoInfoLotto> entry : hm_dati.entrySet())
		{
			EXP_ProdottoInfoLotto pi = entry.getValue();
			String s_codice = pi.getCodice();
			String s_nome = pi.getNome();
			String s_fornitore = pi.getFornitore();
			String s_tipo = pi.getTipo();
			String s_classe = pi.getClasse();
			TreeMap<String, Double> tm_lotto2qta = pi.getTmLotto2qta();
			
			for (Map.Entry<String, Double> entry_qta : tm_lotto2qta.entrySet())
			{
				String lotto = entry_qta.getKey();
				double qta_usata = met.approssimaDouble(entry_qta.getValue(), 1);
				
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
					cell.setCellValue(lotto);
					cell.setCellStyle(stile_dati);
					
					cell = row.createCell(6);
					cell.setCellValue(qta_usata);
					cell.setCellStyle(stile_dati);
					
					row_num++;
				}
			}
		}
		
		sheet.setColumnWidth(0, 2500);
		sheet.setColumnWidth(1, 10000);
		sheet.setColumnWidth(2, 6500);
		sheet.setColumnWidth(3, 4500);
		sheet.setColumnWidth(4, 3500);
		sheet.setColumnWidth(5, 6500);
		sheet.setColumnWidth(6, 5500);
		
		try
		{
			s_file_dest = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
					"\\consumo_prodotti_" + met.getCurrentTSconS() + ".xlsx";
			FileOutputStream fos = new FileOutputStream(s_file_dest);
			
			wb.write(fos);
			
			fos.close();
			
			new OpenDocument(new File(s_file_dest));
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addIOExceptionLog(ex,"");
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