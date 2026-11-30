package export_prodotti;

import export_prodotti.beans.EXP_Prodotto2Lotto;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

/**
 * @author T.BERNASCONI
 */
public class EXP_LottiProdotti
{
	private final Metodi met = new Metodi();
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final TreeMap<String, EXP_Prodotto2Lotto> hm_dati = new TreeMap<>();
	private final NetLogger netLogger = NetLogger.getInstance();
	private String s_nome_file = "";
	private boolean kg = false;
	
	public String run(boolean kg)
	{
		this.kg = kg;
		
		s_nome_file = met.getSaveFolder("export", "CucinaColori").getAbsolutePath() +
				"\\esistenza_magazzino_colori_" +  met.getCurrentTSconS()+ ".xlsx";
		
		if (kg)
			getDatiKG();
		else
			getDati();
		
		createExcel();
		
		return s_nome_file;
	}
	
	private void getDatiKG()
	{
		String sql = "SELECT ap.codice, ap.nome, f.nome, SUM(pm.numero_lotti * pm.peso_lotto) "
				+ "FROM archivio_prodotti ap "
				+ "INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto "
				+ "INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "
				+ "LEFT JOIN prodotti_magazzino pm ON pm.codice_prodotto = ap2f.codice_prodotto AND pm.codice_fornitore = f.codice "
				// MG  archivio_prodotti2fornitore   
				+ "WHERE ap.codice != 'temp' AND ap2f.attivo = 't' "
				+ "AND ap.nome != '' "
				+ "GROUP BY ap.codice, ap.nome, f.nome "
				+ "ORDER BY ap.nome";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql);
			
			con.close();
			
			if (!v_res.isEmpty())
			{
				for (Hashtable<String, String> ht : v_res)
				{
					String codice = ht.get("ap.codice");
					String nome = ht.get("ap.nome");
					String fornitore = ht.get("f.nome");
					String numero_lotti = ht.get("SUM(pm.numero_lotti * pm.peso_lotto)");
					String map_key = nome + ";" + codice + ";" + fornitore;
					EXP_Prodotto2Lotto p2l = hm_dati.getOrDefault(map_key, new EXP_Prodotto2Lotto());
					
					p2l.setCodiceProdotto(codice);
					p2l.setFornitore(fornitore);
					p2l.setNomeProdotto(nome);
					
					if (numero_lotti != null)
						p2l.setQtaLotto(met.approssimaDouble(
								p2l.getQtaLotto() + Double.parseDouble(numero_lotti), 2));
					
					if (hm_dati.containsKey(map_key))
						hm_dati.replace(map_key, p2l);
					else
						hm_dati.put(map_key, p2l);
				}
			}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDatiKG in EXP_LottiProdotti");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql);
		}
	}
	
	private void getDati()
	{
		String sql = "SELECT ap.codice, ap.nome, f.nome, pm.lotto, SUM(pm.numero_lotti) "
				+ "FROM archivio_prodotti ap "
				+ "INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto "
				+ "INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice "
				+ "LEFT JOIN prodotti_magazzino pm ON pm.codice_prodotto = ap2f.codice_prodotto AND pm.codice_fornitore = f.codice "
				// MG  archivio_prodotti2fornitore   
				+ "WHERE ap.codice != 'temp' AND ap2f.attivo = 't' "
				+ "AND ap.nome != '' "
				+ "GROUP BY ap.codice, ap.nome, f.nome, pm.lotto "
				+ "ORDER BY ap.nome";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql);
			
			con.close();
			
			if (!v_res.isEmpty())
				for (Hashtable<String, String> ht : v_res)
				{
					String codice = ht.get("ap.codice");
					String nome = ht.get("ap.nome");
					String fornitore = ht.get("f.nome");
					String lotto = ht.get("pm.lotto");
					String numero_lotti = ht.get("SUM(pm.numero_lotti)");
					String map_key = nome + ";" + codice + ";" + lotto + ";" + fornitore;
					EXP_Prodotto2Lotto p2l = hm_dati.getOrDefault(map_key, new EXP_Prodotto2Lotto());
					
					p2l.setCodiceProdotto(codice);
					p2l.setFornitore(fornitore);
					p2l.setNomeProdotto(nome);
					p2l.setNumeroLotto(lotto);
					
					if (numero_lotti != null)
						p2l.setQtaLotto(met.approssimaDouble(
								p2l.getQtaLotto() + Double.parseDouble(numero_lotti), 2));
					
					if (hm_dati.containsKey(map_key))
						hm_dati.replace(map_key, p2l);
					else
						hm_dati.put(map_key, p2l);
				}
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getDati in EXP_LottiProdotti");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, sql);
		}
	}
	
	private void createExcel()
	{
		File f_out = new File(s_nome_file);
		XSSFWorkbook wb = new XSSFWorkbook();
		XSSFSheet sheet = wb.createSheet();
		int row_index = 0;
		XSSFRow row = sheet.createRow(row_index);
		XSSFCellStyle cs_intestazione = creaStileIntestazione(wb);
		XSSFCellStyle cs_default = creaStileDefault(wb);
		XSSFCell cell = row.createCell(0);
		
		sheet.getPrintSetup().setLandscape(true);
		sheet.getPrintSetup().setPaperSize(XSSFPrintSetup.A4_PAPERSIZE);
		
		cell.setCellValue("Codice");
		cell.setCellStyle(cs_intestazione);
		
		cell = row.createCell(1);
		cell.setCellValue("Nome");
		cell.setCellStyle(cs_intestazione);
		
		cell = row.createCell(2);
		cell.setCellValue("Fornitore");
		cell.setCellStyle(cs_intestazione);
		
		if (!kg)
		{
			cell = row.createCell(3);
			cell.setCellValue("Lotto");
			cell.setCellStyle(cs_intestazione);
			
			cell = row.createCell(4);
			cell.setCellValue("Qta lotti");
			cell.setCellStyle(cs_intestazione);
		}
		else
		{
			cell = row.createCell(3);
			cell.setCellValue("Qta (kg)");
			cell.setCellStyle(cs_intestazione);
		}
		
		for (Map.Entry<String, EXP_Prodotto2Lotto> entry : hm_dati.entrySet())
		{
			row_index++;
			row = sheet.createRow(row_index);
			
			EXP_Prodotto2Lotto p2l = entry.getValue();
			
			cell = row.createCell(0);
			cell.setCellValue(p2l.getCodiceProdotto());
			cell.setCellStyle(cs_default);
			
			cell = row.createCell(1);
			cell.setCellValue(p2l.getNomeProdotto());
			cell.setCellStyle(cs_default);
			
			cell = row.createCell(2);
			cell.setCellValue(p2l.getFornitore());
			cell.setCellStyle(cs_default);
			
			if (!kg)
			{
				cell = row.createCell(3);
				cell.setCellValue(p2l.getNumeroLotto());
				cell.setCellStyle(cs_default);
				
				cell = row.createCell(4);
				cell.setCellValue(p2l.getQtaLotto());
				cell.setCellStyle(cs_default);
			}
			else
			{
				cell = row.createCell(3);
				cell.setCellValue(p2l.getQtaLotto());
				cell.setCellStyle(cs_default);
			}
		}
		
		sheet.setColumnWidth(0, 3000);
		sheet.setColumnWidth(1, 13000);
		sheet.setColumnWidth(2, 9000);
		
		if (!kg)
		{
			sheet.setColumnWidth(3, 5500);
			sheet.setColumnWidth(4, 2300);
		}
		else
			sheet.setColumnWidth(3, 2300);
		
		// blocca celle
		sheet.createFreezePane(0, 1);
		
		//ripete per la stampa
		sheet.setRepeatingRows(new CellRangeAddress(0, 0, 0, 4));
		
		try
		{
			FileOutputStream fos = new FileOutputStream(f_out, false);
			
			wb.write(fos);
			
			fos.close();
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo creaExcel in EXP_LottiProdotti");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, "");
		}
	}
	
	private XSSFCellStyle creaStileIntestazione(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont f = wb.createFont();
		
		cs.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
		f.setBold(true);
		cs.setFont(f);
		
		return cs;
	}
	
	private XSSFCellStyle creaStileDefault(XSSFWorkbook wb)
	{
		XSSFCellStyle cs = wb.createCellStyle();
		XSSFFont f = wb.createFont();
		
		cs.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
		cs.setAlignment(HorizontalAlignment.LEFT);
		f.setBold(false);
		cs.setFont(f);
		
		return cs;
	}
}