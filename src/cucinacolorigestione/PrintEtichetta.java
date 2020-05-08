package cucinacolorigestione;

import org.apache.pdfbox.pdmodel.PDDocument;

import javax.print.PrintService;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.IOException;

public class PrintEtichetta
{
	public PrintEtichetta() { }
	
	public void setPrinter(String s)
	{
		s_printer = s;
	}
	
	public void setPath(String s)
	{
		s_path = s;
	}
	
	public void run()
	{
		
		boolean silentPrint = true;
		String printerindx = "1";
		
		System.out.println("path: " + s_path);
		PDDocument document = null;
		try
		{
			try
			{
				String s_file = "";
				s_file = s_path;
				System.out.println(s_file);
				document = PDDocument.load(s_file);
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
			}
			
			PrinterJob printJob = PrinterJob.getPrinterJob();
			
			if (printerindx != null)
			{
				PrintService[] printServices = PrinterJob.lookupPrintServices();
				System.out.println("mia: " + s_printer);
				for (PrintService printService : printServices)
				{
					System.out.println(printService.getName());
					if (printService.getName().equals(s_printer))
					{
						try
						{
							printJob.setPrintService(printService);
							break;
						}
						catch (PrinterException ex)
						{
							ex.printStackTrace();
						}
					}
				}
			}
			
			if (silentPrint)
			{
				try
				{
					document.silentPrint(printJob);
				}
				catch (java.awt.print.PrinterException ex)
				{
					ex.printStackTrace();
				}
			}
			else
			{
				try
				{
					document.print(printJob);
				}
				catch (java.awt.print.PrinterException ex)
				{
					ex.printStackTrace();
				}
			}
		}
		finally
		{
			if (document != null)
			{
				try
				{
					document.close();
				}
				catch (IOException ex)
				{
					ex.printStackTrace();
				}
			}
		}
	}
	
	private String s_printer = "";
	private String s_path = "";
}
