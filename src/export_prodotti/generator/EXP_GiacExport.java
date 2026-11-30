package export_prodotti.generator;

import export_prodotti.beans.*;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.OpenDocument;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import sing.FornitoreSing;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EXP_GiacExport
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final TreeMap<String, EXP_GiacProdottoExcel> tm_dati_totale_1 = new TreeMap<>();
	private final TreeMap<String, EXP_GiacProdottoExcel> tm_dati_totale_2 = new TreeMap<>();
	private final Metodi met = new Metodi();
	private final NetLogger netLogger = NetLogger.getInstance();
	private final EXP_ExportType exportType;
	private final EXP_GiacQuery q;
	private String data_inizio = "";
	private String data_fine = "";
	private String xlsx_data_inizio = "";
	private String xlsx_data_fine = "";
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_mag_1 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_in_1 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_cc_1 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_mag_2 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_in_2 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_cc_2 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_uscite_1 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_uscite_2 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoStock> tm_dati_in_between = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoExcelProduzione> tm_dati_in_prod_1 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoExcelProduzione> tm_dati_in_prod_2 = new TreeMap<>();
	private TreeMap<String, EXP_GiacProdottoExcelProduzione> tm_dati_gia_iniz= new TreeMap<>();
	
	public EXP_GiacExport(String data_inizio, String data_fine, EXP_ExportType exportType, String tipo_prod)
	{
		this.data_inizio = data_inizio;
		this.data_fine = data_fine;
		this.exportType = exportType;
		
		q = new EXP_GiacQuery(this.exportType, tipo_prod);
	}
	
	public void run()
	{
		q.computeData(data_inizio, ">=");
		
		tm_dati_gia_iniz = q.getGiacenzaIniziale();
		tm_dati_mag_1 = q.getDatiProdottiMagazzino();
		tm_dati_in_1 = q.getDatiProdottiArrivi();
		tm_dati_cc_1 = q.getDatiProdottiUso();
		tm_uscite_1 = q.getDatiUscite();
		
		q.loadDatiUsoPeriodo(data_inizio, data_fine);
		q.computeData(data_fine, ">=");
		
		q.loadDatiUsoPeriodo(data_inizio, data_fine);
		tm_dati_mag_2 = q.getDatiProdottiMagazzino();
		tm_dati_in_2 = q.getDatiProdottiArrivi();
		tm_dati_cc_2 = q.getDatiProdottiUso();
		tm_uscite_2 = q.getDatiUscite();
		
		tm_dati_in_between = q.loadDatiProdottiInBetween(data_inizio, data_fine);
		
		//TODO: Sistemare con un
		//q.loadQtaInProduzione(data_inizio);
		tm_dati_in_prod_1 = q.getDatiInProduzione();
		
		//TODO: rimettere variabile
		q.loadQtaInProduzione(data_fine);
		//q.loadQtaInProduzione("2021-12-01"); Enrico
		
		tm_dati_in_prod_2 = q.getDatiInProduzione();
		
		calcolaTotale();
		
		if (exportType == EXP_ExportType.GIACENZE || exportType == EXP_ExportType.GIACENZE_FISCALE)
		{
			setCorrectDataInizio();
			setCorrectDataFine();
		}
		
		creaExcelRag();
	}
	
	private void calcolaTotale()
	{
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_mag_1.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_1.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(e_temp.getValue());
				
				tm_dati_totale_1.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_in_1.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_1.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() - e_temp.getValue());
				
				tm_dati_totale_1.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_cc_1.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_1.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() + e_temp.getValue());
				
				tm_dati_totale_1.put(key, pe);
			}
		}
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_uscite_1.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_1.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() + e_temp.getValue());
				
				tm_dati_totale_1.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_mag_2.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_2.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(e_temp.getValue());
				
				tm_dati_totale_2.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_in_2.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_2.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() - e_temp.getValue());
				
				tm_dati_totale_2.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_dati_cc_2.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_2.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() + e_temp.getValue());
				
				tm_dati_totale_2.put(key, pe);
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoStock> entry : tm_uscite_2.entrySet())
		{
			EXP_GiacProdottoStock p = entry.getValue();
			TreeMap<String, Double> tm_temp = p.getLotti2Qta();
			
			for (Map.Entry<String, Double> e_temp : tm_temp.entrySet())
			{
				String key = p.getCodice() + ";" + e_temp.getKey() + ";" + p.getFornitore();
				EXP_GiacProdottoExcel pe = tm_dati_totale_2.getOrDefault(key, new EXP_GiacProdottoExcel());
				
				pe.setCodice(p.getCodice());
				pe.setNome(p.getNome());
				pe.setFornitore(p.getFornitore());
				pe.setQta(pe.getQta() + e_temp.getValue());
				
				tm_dati_totale_2.put(key, pe);
			}
		}
	}
	
	private ArrayList<String> getListaLotti(String codice, String fornitore)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (Map.Entry<String, EXP_GiacProdottoExcel> entry : tm_dati_totale_1.entrySet())
		{
			EXP_GiacProdottoExcel pe = entry.getValue();
			
			if (fornitore == null)
			{
				if (pe.getCodice().equals(codice))
				{
					String lotto = entry.getKey().split(";")[1];
					
					if (!al_out.contains(lotto))
						al_out.add(lotto);
				}
			}
			else
			{
				if (pe.getCodice().equals(codice) && pe.getFornitore().equals(fornitore))
				{
					String lotto = entry.getKey().split(";")[1];
					
					if (!al_out.contains(lotto))
						al_out.add(lotto);
				}
			}
		}
		
		for (Map.Entry<String, EXP_GiacProdottoExcel> entry : tm_dati_totale_2.entrySet())
		{
			EXP_GiacProdottoExcel pe = entry.getValue();
			
			if (fornitore == null)
			{
				if (pe.getCodice().equals(codice))
				{
					String lotto = entry.getKey().split(";")[1];
					
					if (!al_out.contains(lotto))
						al_out.add(lotto);
				}
			}
			else
			{
				if (pe.getCodice().equals(codice) && pe.getFornitore().equals(fornitore))
				{
					String lotto = entry.getKey().split(";")[1];
					
					if (!al_out.contains(lotto))
						al_out.add(lotto);
				}
			}
		}
		
		return al_out;
	}
	
	private ArrayList<String> getListaProdotti()
	{
		ArrayList<String> al_out = new ArrayList<>();
		Set<String> s_1 = tm_dati_totale_1.keySet();
		Set<String> s_2 = tm_dati_totale_2.keySet();
		
		for (String s : s_1)
		{
			String codice = s.split(";")[0];
			String fornitore = s.split(";")[2];
			String key = codice + ";" + fornitore;
			
			if (!al_out.contains(key))
				al_out.add(key);
		}
		
		for (String s : s_2)
		{
			String codice = s.split(";")[0];
			String fornitore = s.split(";")[2];
			String key = codice + ";" + fornitore;
			
			if (!al_out.contains(key))
				al_out.add(key);
		}
		
		return al_out;
	}
	
	private ArrayList<String> getListaProdottiRag()
	{
		ArrayList<String> al_out = new ArrayList<>();
		Set<String> s_1 = tm_dati_totale_1.keySet();
		Set<String> s_2 = tm_dati_totale_2.keySet();
		
		for (String s : s_1)
		{
			String codice = s.split(";")[0];
			
			if (!al_out.contains(codice))
				al_out.add(codice);
		}
		
		for (String s : s_2)
		{
			String codice = s.split(";")[0];
			
			if (!al_out.contains(codice))
				al_out.add(codice);
		}
		
		return al_out;
	}
	
	private EXP_GiacProdottoStock getProdottoByCodice(String codice, String fornitore)
	{
		String key = codice + ";" + fornitore;
		
		if (tm_dati_cc_1.containsKey(key))
			return tm_dati_cc_1.get(key);
		
		if (tm_dati_cc_2.containsKey(key))
			return tm_dati_cc_2.get(key);
		
		if (tm_dati_in_1.containsKey(key))
			return tm_dati_in_1.get(key);
		
		if (tm_dati_in_2.containsKey(key))
			return tm_dati_in_2.get(key);
		
		if (tm_dati_mag_1.containsKey(key))
			return tm_dati_mag_1.get(key);
		
		if (tm_dati_mag_2.containsKey(key))
			return tm_dati_mag_2.get(key);
		
		if (tm_uscite_1.containsKey(key))
			return tm_uscite_1.get(key);
		
		if (tm_uscite_2.containsKey(key))
			return tm_uscite_2.get(key);
		
		return null;
	}
	
	private XSSFCellStyle creaStileCella(XSSFWorkbook wb, boolean bold, boolean border, HorizontalAlignment ha, VerticalAlignment va)
	{
		XSSFFont font = wb.createFont();
		
		font.setBold(bold);
		font.setFontHeightInPoints((short) 11);
		font.setFontName("Verdana");
		
		XSSFCellStyle cs = wb.createCellStyle();
		
		cs.setFont(font);
		
		if (border)
		{
			cs.setBorderBottom(BorderStyle.HAIR);
			cs.setBorderLeft(BorderStyle.HAIR);
			cs.setBorderRight(BorderStyle.HAIR);
			cs.setBorderTop(BorderStyle.HAIR);
		}
		
		cs.setAlignment(ha);
		cs.setVerticalAlignment(va);
		cs.setWrapText(true);
		
		return cs;
	}
	
	private void creaCellaStringa(XSSFSheet sh, XSSFRow row, XSSFCellStyle cs, int index, String testo, CellRangeAddress cra)
	{
		XSSFCell cell = row.createCell(index);
		
		cell.setCellStyle(cs);
		cell.setCellValue(testo);
		
		if (cra != null)
			sh.addMergedRegion(cra);
	}
	
	private void creaCellaNumero(XSSFSheet sh, XSSFRow row, XSSFCellStyle cs, int index, double valore, CellRangeAddress cra)
	{
		XSSFCell cell = row.createCell(index);
		
		cell.setCellStyle(cs);
		cell.setCellValue(valore);
		
		if (cra != null)
			sh.addMergedRegion(cra);
	}
	
	private void setCorrectDataFine()
	{
		LocalDate ld_end = LocalDate.parse(data_fine, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		
		ld_end = ld_end.minusDays(1);
		
		xlsx_data_fine = ld_end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}
	
	private void setCorrectDataInizio()
	{
		LocalDate ld_start = LocalDate.parse(data_inizio, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		
		xlsx_data_inizio = ld_start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}
	
	private void creaIntestazioneRag(XSSFWorkbook wb, XSSFSheet sh)
	{
		XSSFRow row = sh.createRow(0);
		XSSFCellStyle cs = creaStileCella(wb, true, true, HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
		
		creaCellaStringa(sh, row, cs, 0, "Codice", null);
		creaCellaStringa(sh, row, cs, 1, "Nome", null);
		
		switch (exportType)
		{
			case GIACENZE:
				creaCellaStringa(sh, row, cs, 2, "Giacenza al " + xlsx_data_inizio, null);
				creaCellaStringa(sh, row, cs, 3, "Arrivati", null);
				creaCellaStringa(sh, row, cs, 4, "Consumo periodo", null);
				creaCellaStringa(sh, row, cs, 5, "Giacenza al " + xlsx_data_fine, null);
				creaCellaStringa(sh, row, cs, 6, "Valore magazzino", null);
				break;
			case CONSUMO_PRODOTTI:
				creaCellaStringa(sh, row, cs, 2, "Fornitore", null);
				creaCellaStringa(sh, row, cs, 3, "Tipo", null);
				creaCellaStringa(sh, row, cs, 4, "Classe", null);
				creaCellaStringa(sh, row, cs, 5, "Arrivati", null);
				creaCellaStringa(sh, row, cs, 6, "Aperti", null);
				creaCellaStringa(sh, row, cs, 7, "Consumo", null);
				break;
			case CONSUMO_PRODOTTI_LOTTO:
				creaCellaStringa(sh, row, cs, 2, "Lotto", null);
				creaCellaStringa(sh, row, cs, 3, "Fornitore", null);
				creaCellaStringa(sh, row, cs, 4, "Tipo", null);
				creaCellaStringa(sh, row, cs, 5, "Classe", null);
				creaCellaStringa(sh, row, cs, 6, "Consumo", null);
				break;
			case GIACENZE_FISCALE:
				creaCellaStringa(sh, row, cs, 2, "Giacenza al " + xlsx_data_inizio, null);
				creaCellaStringa(sh, row, cs, 3, "Arrivati", null);
				creaCellaStringa(sh, row, cs, 4, "Consumo periodo", null);
				creaCellaStringa(sh, row, cs, 5, "Giacenza al " + xlsx_data_fine, null);
				creaCellaStringa(sh, row, cs, 6, "Valore magazzino", null);
				break;
			default:
				break;
		}
		
		row.setHeightInPoints(35);
	}
	
	private void creaExcelRag()
	{
		XSSFWorkbook wb = new XSSFWorkbook();
		XSSFSheet sh = wb.createSheet();
		
		creaIntestazioneRag(wb, sh);
		
		sh.createFreezePane(0, 1);
		
		XSSFCellStyle cs = creaStileCella(wb, false, true, HorizontalAlignment.CENTER, VerticalAlignment.CENTER);
		int start_row = 1;
		ArrayList<String> al_prodotti_fornitore = getListaProdotti();
		ArrayList<String> al_prodotti = getListaProdottiRag();
		TreeMap<String, String> tm_info2merge = new TreeMap<>();
		
		for (String cod_prod : al_prodotti)
		{
			XSSFRow row;
			EXP_GiacProdottoStock p_info = null;
			double tot_inizio = 0d;
			double arrivi = 0d;
			double consumo = 0d;
			double tot_fine = 0d;
			boolean valGiaInz=true;
			ArrayList<String> al_fornitori = getFornitoriByProdotto(cod_prod, al_prodotti_fornitore);
			ArrayList<EXP_GiacProdottoPrezzo> al_prezzi = new ArrayList<>();
			
			if(cod_prod.equalsIgnoreCase("F5403")==true){
				valGiaInz=true;
			}
			
			for (String fornitore : al_fornitori)
			{
				if (p_info == null)
					p_info = getProdottoByCodice(cod_prod, fornitore);
				
				ArrayList<String> al_lotti = getListaLotti(cod_prod, fornitore);
				
				for (String lotto : al_lotti)
				{
					double temp_tot_inizio = 0d;
					double temp_arrivi = 0d;
					double temp_consumo = 0d;
					double temp_tot_fine = 0d;
					String key = cod_prod + ";" + lotto + ";" + fornitore;
					EXP_GiacProdottoExcel p_one = tm_dati_totale_1.get(key);
					EXP_GiacProdottoExcel p_two = tm_dati_totale_2.get(key);
					EXP_GiacProdottoStock p_in_between = tm_dati_in_between.get(key);
					EXP_GiacProdottoExcelProduzione p_prod_1 = tm_dati_in_prod_1.get(key);
					EXP_GiacProdottoExcelProduzione p_prod_2 = tm_dati_in_prod_2.get(key);
					EXP_GiacProdottoExcelProduzione p_gia_iniz = tm_dati_gia_iniz.get(cod_prod);
					
					if (exportType == EXP_ExportType.GIACENZE_FISCALE){
						if (p_gia_iniz != null && valGiaInz){
							temp_tot_inizio += p_gia_iniz.getQta();
							valGiaInz = false;
						}
					}else{
						if (p_one != null)
							temp_tot_inizio += p_one.getQta();
					}
					
					if (p_two != null)
						temp_tot_fine += p_two.getQta();
					
					if (p_in_between != null)
					{
						double totale = 0;
						
						for (Map.Entry<String, Double> entry : p_in_between.getLotti2Qta().entrySet())
							totale += entry.getValue();
						
						temp_arrivi += totale;
					}
					
					if (p_prod_1 != null)
						if (p_prod_1.getQta() > 0)
							temp_tot_inizio += p_prod_1.getQta();
					
					if (p_prod_2 != null)
						if (p_prod_2.getQta() > 0)
							temp_tot_fine += p_prod_2.getQta();
					
					temp_consumo += temp_tot_inizio + temp_arrivi - temp_tot_fine;
					
					if (exportType != EXP_ExportType.GIACENZE_FISCALE){
						if (temp_consumo < 0)
							temp_consumo = 0;
					}

					
					consumo += temp_consumo;
					tot_inizio += temp_tot_inizio;
					tot_fine += temp_tot_fine;
					arrivi += temp_arrivi;
					
					if (exportType == EXP_ExportType.CONSUMO_PRODOTTI_LOTTO)
					{
						row = sh.createRow(start_row);
						
						assert p_info != null;
						
						String mapKey_merge = cod_prod + ";" + p_info.getNome() + ";" + fornitore;
						
						if (!tm_info2merge.containsKey(mapKey_merge))
							tm_info2merge.put(mapKey_merge, start_row + ";" + start_row);
						else
						{
							String row_info = tm_info2merge.get(mapKey_merge);
							int end_row = Integer.parseInt(row_info.split(";")[1]);
							
							if (start_row > end_row)
								tm_info2merge.replace(mapKey_merge, row_info.split(";")[0] + ";" + start_row);
						}
						
						creaCellaStringa(sh, row, cs, 0, cod_prod, null);
						creaCellaStringa(sh, row, cs, 1, p_info.getNome(), null);
						creaCellaStringa(sh, row, cs, 2, lotto, null);
						creaCellaStringa(sh, row, cs, 3, fornitore, null);
						creaCellaStringa(sh, row, cs, 4, p_info.getTipo(), null);
						creaCellaStringa(sh, row, cs, 5, p_info.getClasse(), null);
						creaCellaNumero(sh, row, cs, 6, consumo, null);
						
						row.setHeightInPoints(20);
						
						start_row++;
						
						tot_inizio = 0;
						arrivi = 0;
						consumo = 0;
						tot_fine = 0;
					}
					else if (exportType == EXP_ExportType.GIACENZE || exportType == EXP_ExportType.GIACENZE_FISCALE)
						al_prezzi.addAll(getListaPrezzi(cod_prod, FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice(), lotto, temp_tot_fine));
				}
				
				if (exportType == EXP_ExportType.CONSUMO_PRODOTTI)
				{
					row = sh.createRow(start_row);
					
					creaCellaStringa(sh, row, cs, 0, cod_prod, null);
					
					assert p_info != null;
					
					Double qta_aperta = q.getQtaAperta(p_info.getCodice(), FornitoreSing.getInstance(false).getFornitoreByNome(fornitore).getCodice(),
							data_inizio, data_fine);
					
					creaCellaStringa(sh, row, cs, 1, p_info.getNome(), null);
					creaCellaStringa(sh, row, cs, 2, fornitore, null);
					creaCellaStringa(sh, row, cs, 3, p_info.getTipo(), null);
					creaCellaStringa(sh, row, cs, 4, p_info.getClasse(), null);
					creaCellaNumero(sh, row, cs, 5, arrivi, null);
					creaCellaNumero(sh, row, cs, 6, qta_aperta == null ? 0 : qta_aperta, null);
					creaCellaNumero(sh, row, cs, 7, consumo, null);
					
					row.setHeightInPoints(20);
					
					start_row++;
					
					tot_inizio = 0;
					arrivi = 0;
					consumo = 0;
					tot_fine = 0;
				}
			}
			
			if (exportType == EXP_ExportType.GIACENZE || exportType == EXP_ExportType.GIACENZE_FISCALE)
			{
				double d_costo_tot = 0d;
				TreeMap<String, ArrayList<EXP_GiacProdottoPrezzo>> tm_lotto2prezzi = getLotto2Prezzi(al_prezzi);
				
				for (Map.Entry<String, ArrayList<EXP_GiacProdottoPrezzo>> entry : tm_lotto2prezzi.entrySet())
				{
					double d_temp_qta = 0d;
					double d_temp_costo = 0d;
					
					for (EXP_GiacProdottoPrezzo prodottoPrezzo : entry.getValue())
					{
						d_temp_qta += prodottoPrezzo.getQtaArrivo();
						d_temp_costo += prodottoPrezzo.getQtaArrivo() * prodottoPrezzo.getCostoKg();
					}
					
					d_costo_tot += d_temp_costo / d_temp_qta * entry.getValue().get(0).getGiacFinale();
				}
				
				row = sh.createRow(start_row);
				
				creaCellaStringa(sh, row, cs, 0, cod_prod, null);
				
				assert p_info != null;
				
				creaCellaStringa(sh, row, cs, 1, p_info.getNome(), null);
				creaCellaNumero(sh, row, cs, 2, tot_inizio, null);
				creaCellaNumero(sh, row, cs, 3, arrivi, null);
				creaCellaNumero(sh, row, cs, 4, consumo, null);
				creaCellaNumero(sh, row, cs, 5, tot_fine, null);
				creaCellaNumero(sh, row, cs, 6, met.approssimaDouble(d_costo_tot, 2), null);
				
				row.setHeightInPoints(20);
				
				start_row++;
			}
		}
		
		for (Map.Entry<String, String> entry_merge : tm_info2merge.entrySet())
		{
			int row_start = Integer.parseInt(entry_merge.getValue().split(";")[0]);
			int row_end = Integer.parseInt(entry_merge.getValue().split(";")[1]);
			
			sh.addMergedRegion(new CellRangeAddress(row_start, row_end, 0, 0));
			sh.addMergedRegion(new CellRangeAddress(row_start, row_end, 1, 1));
			sh.addMergedRegion(new CellRangeAddress(row_start, row_end, 3, 3));
			sh.addMergedRegion(new CellRangeAddress(row_start, row_end, 4, 4));
			sh.addMergedRegion(new CellRangeAddress(row_start, row_end, 5, 5));
		}
		
		String start_file_name = "";
		
		switch (exportType)
		{
			case GIACENZE:
				for (int i = 2; i <= 6; i++)
					sh.setColumnWidth(i, 4200);
				
				sh.setColumnWidth(0, 3800);
				sh.setColumnWidth(1, 13000);
				
				start_file_name = "giacenze";
				break;
			case CONSUMO_PRODOTTI:
				for (int i = 5; i <= 7; i++)
					sh.setColumnWidth(i, 4200);
				
				sh.setColumnWidth(0, 3800);
				sh.setColumnWidth(1, 13000);
				sh.setColumnWidth(2, 13000);
				sh.setColumnWidth(3, 5000);
				sh.setColumnWidth(4, 5000);
				
				start_file_name = "consumo_prodotti";
				break;
			case CONSUMO_PRODOTTI_LOTTO:
				sh.setColumnWidth(0, 3800);
				sh.setColumnWidth(1, 13000);
				sh.setColumnWidth(2, 13000);
				sh.setColumnWidth(3, 13000);
				sh.setColumnWidth(4, 5000);
				sh.setColumnWidth(5, 5000);
				sh.setColumnWidth(6, 4200);
				
				start_file_name = "consumo_prodotti_lotto";
				break;
			case GIACENZE_FISCALE:
				for (int i = 2; i <= 6; i++)
					sh.setColumnWidth(i, 4200);
				
				sh.setColumnWidth(0, 3800);
				sh.setColumnWidth(1, 13000);
				
				start_file_name = "giacenze_fiscale";
				break;
				
			default:
				break;
		}
		
		String file_name = met.getSaveFolder("export", "CucinaColori").getAbsolutePath()
				+ "\\" + start_file_name + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
		
		try
		{
			FileOutputStream fos = new FileOutputStream(file_name);
			
			wb.write(fos);
			
			fos.close();
			
			new OpenDocument(new File(file_name));
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo creaExcelRag in EXP_GiacExport");
			netLogger.addExceptionLogString(LogType.IO_EXC, ex, file_name);
		}
	}
	
	private TreeMap<String, ArrayList<EXP_GiacProdottoPrezzo>> getLotto2Prezzi(ArrayList<EXP_GiacProdottoPrezzo> al_prezzi)
	{
		TreeMap<String, ArrayList<EXP_GiacProdottoPrezzo>> tm_out = new TreeMap<>();
		
		for (EXP_GiacProdottoPrezzo prodottoPrezzo : al_prezzi)
		{
			ArrayList<EXP_GiacProdottoPrezzo> al_curr = tm_out.getOrDefault(prodottoPrezzo.getLotto(), new ArrayList<>());
			
			al_curr.add(prodottoPrezzo);
			
			tm_out.put(prodottoPrezzo.getLotto(), al_curr);
		}
		
		return tm_out;
	}
	
	private ArrayList<String> getFornitoriByProdotto(String codice, ArrayList<String> al_prod_for)
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		for (String s : al_prod_for)
		{
			String cod_list = s.split(";")[0];
			String for_list = s.split(";")[1];
			
			if (cod_list.equals(codice))
				if (!al_out.contains(for_list))
					al_out.add(for_list);
		}
		
		return al_out;
	}
	
	private ArrayList<EXP_GiacProdottoPrezzo> getListaPrezzi(String codice, String fornitore, String lotto, double giac_finale)
	{
		String sql_select = "SELECT prezzo, (numero_lotti * peso_lotto) " +
				"FROM prodotti_in " +
				"WHERE codice_prodotto = '" + codice + "' " +
				"AND codice_fornitore = '" + fornitore + "' " +
				"AND lotto = '" + lotto + "' " +
				"AND data_arrivo <= '" + data_fine + " 23:59:59' " +
				"AND prezzo IS NOT NULL";
		Vector<String> v_par = new Vector<>();
		
		v_par.add("prezzo");
		v_par.add("qta");
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select, v_par);
			
			con.close();
			
			if (v_res == null || v_res.isEmpty())
				return new ArrayList<>();
			
			ArrayList<EXP_GiacProdottoPrezzo> al_out = new ArrayList<>();
			
			for (Hashtable<String, String> ht_res : v_res)
			{
				double prezzo = Double.parseDouble(ht_res.get("prezzo"));
				double qta = Double.parseDouble(ht_res.get("qta"));
				EXP_GiacProdottoPrezzo prodottoPrezzo = new EXP_GiacProdottoPrezzo();
				
				prodottoPrezzo.setLotto(lotto);
				prodottoPrezzo.setCodFornitore(fornitore);
				prodottoPrezzo.setCostoKg(prezzo);
				prodottoPrezzo.setQtaArrivo(qta);
				prodottoPrezzo.setGiacFinale(giac_finale);
				
				al_out.add(prodottoPrezzo);
			}
			
			return al_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo getListaPrezzi in EXP_GiacExport");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return new ArrayList<>();
		}
	}
}
