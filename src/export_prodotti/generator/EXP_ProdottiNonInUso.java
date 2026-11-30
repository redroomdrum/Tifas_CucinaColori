package export_prodotti.generator;

import cucinacolorigestione.beans.Prodotto;
import my.metodi.Metodi;
import network.NetLogger;
import network.beans.LogType;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.*;
import sing.ListaProdottiSing;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;

public class EXP_ProdottiNonInUso
{
	public String run(LocalDate from, LocalDate to)
	{
		ArrayList<Prodotto>	al_prodotti = ListaProdottiSing.getInstance().getListaProdotti();

		ArrayList<Prodotto>	al_prodotti_inrange = new ArrayList<>();
		ArrayList<Prodotto>	al_prodotti_range_unknow = new ArrayList<>();

		for (Prodotto prod : al_prodotti){
			// MG  archivio_prodotti2fornitore   
			if (prod.getUso() == true || !prod.isAttivoFornitore())
				continue;

			if (prod.getDataFineUtilizzo() == null) {
				al_prodotti_range_unknow.add(prod);
				continue;
			}
			String date = prod.getDataFineUtilizzo();

			if (  from != null && date.compareTo(from.toString()) < 0){
				continue;
			}

			if (  to != null && date.compareTo(to.toString()) > 0){
				continue;
			}

			al_prodotti_inrange.add(prod);

		}

		al_prodotti_inrange.sort(Comparator.comparing(Prodotto::getCodice).thenComparing(Prodotto::getNome).thenComparing(Prodotto::getFornitore));
		al_prodotti_range_unknow.sort(Comparator.comparing(Prodotto::getCodice).thenComparing(Prodotto::getNome).thenComparing(Prodotto::getFornitore));

		String s_nome_file = new Metodi().getSaveFolder("export", "CucinaColori").getAbsolutePath() +
				"\\prodotti_NON_in_uso_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
		
		creaExcel(s_nome_file, al_prodotti_inrange, al_prodotti_range_unknow, from, to);
		
		return s_nome_file;
	}
	
	private void creaExcel(String nome_file,ArrayList<Prodotto> al_prodotti_range,  ArrayList<Prodotto> al_prodotti_rangeUnkown, LocalDate from, LocalDate to)
	{
		try
		{
			XSSFWorkbook wb = new XSSFWorkbook();
			XSSFSheet sheet = wb.createSheet();
			XSSFSheet sheet2 = wb.createSheet();
			
			creaIntestazione(wb, sheet,  from , to);
			creaIntestazione(wb, sheet2, from , to);

			inserisciDati(wb, sheet, al_prodotti_range);
			inserisciDati(wb, sheet2, al_prodotti_rangeUnkown);

			sheet.setColumnWidth(0, 2692);
			sheet.setColumnWidth(1, 11000);
			sheet.setColumnWidth(2, 8300);
			sheet.setColumnWidth(3, 11000);

			sheet2.setColumnWidth(0, 2692);
			sheet2.setColumnWidth(1, 11000);
			sheet2.setColumnWidth(2, 8300);
			sheet2.setColumnWidth(3, 11000);

			FileOutputStream fos = new FileOutputStream(nome_file);
			wb.write(fos);
			
			fos.close();
		}
		catch (IOException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo creaExcel della classe EXP_ProdottiUso");
			NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, e, "");
		}
	}
	
	private void creaIntestazione(XSSFWorkbook wb, XSSFSheet sheet, LocalDate from, LocalDate to)
	{
		XSSFCellStyle cs_intest_data = creaStileCella(wb, true, false, HorizontalAlignment.LEFT);
		XSSFCellStyle cs_intest = creaStileCella(wb, true, true, HorizontalAlignment.CENTER);
		XSSFRow row = sheet.createRow(0);
		XSSFCell cell = row.createCell(0);

		String title = "Lista prodotti Non in uso ";

		if (from != null)
			title += " dal " + from.toString();

		if (to != null)
			title += " al " + to.toString();

		cell.setCellValue(title);
		cell.setCellStyle(cs_intest_data);
		
		row = sheet.createRow(2);
		
		cell = row.createCell(0);
		
		cell.setCellValue("Codice");
		cell.setCellStyle(cs_intest);
		
		cell = row.createCell(1);
		
		cell.setCellValue("Nome");
		cell.setCellStyle(cs_intest);
		
		cell = row.createCell(2);
		
		cell.setCellValue("Fornitore");
		cell.setCellStyle(cs_intest);


		cell = row.createCell(3);

		cell.setCellValue("Fine Utilizzo");
		cell.setCellStyle(cs_intest);

	}
	
	private void inserisciDati(XSSFWorkbook wb, XSSFSheet sheet, ArrayList<Prodotto> al_prodotti)
	{
		XSSFCellStyle cs_center = creaStileCella(wb, false, true, HorizontalAlignment.CENTER);
		XSSFCellStyle cs_left = creaStileCella(wb, false, true, HorizontalAlignment.LEFT);
		int curr_row = 3;
		
		for (Prodotto prodotto : al_prodotti)
		{
			XSSFRow row = sheet.createRow(curr_row);
			XSSFCell cell = row.createCell(0);
			
			cell.setCellValue(prodotto.getCodice());
			cell.setCellStyle(cs_center);
			
			cell = row.createCell(1);
			
			cell.setCellValue(prodotto.getNome());
			cell.setCellStyle(cs_left);
			
			cell = row.createCell(2);
			
			cell.setCellValue(prodotto.getFornitore());
			cell.setCellStyle(cs_left);


			cell = row.createCell(3);

			if (prodotto.getDataFineUtilizzo() == null){
				cell.setCellValue("N.D.");
				cell.setCellStyle(cs_left);
			}else {
				cell.setCellValue(prodotto.getDataFineUtilizzo().toString());
				cell.setCellStyle(cs_left);
			}


			curr_row++;
		}
	}
	
	private XSSFCellStyle creaStileCella(XSSFWorkbook wb, boolean bold, boolean border, HorizontalAlignment h_align)
	{
		XSSFFont font = wb.createFont();
		XSSFCellStyle cellStyle = wb.createCellStyle();
		
		font.setBold(bold);
		
		cellStyle.setFont(font);
		cellStyle.setAlignment(h_align);
		cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		
		if (border)
		{
			cellStyle.setBorderBottom(BorderStyle.THIN);
			cellStyle.setBorderTop(BorderStyle.THIN);
			cellStyle.setBorderLeft(BorderStyle.THIN);
			cellStyle.setBorderRight(BorderStyle.THIN);
		}
		
		return cellStyle;
	}
}