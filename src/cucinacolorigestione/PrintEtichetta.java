package cucinacolorigestione;

import network.NetLogger;
import network.beans.LogType;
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
		
		PDDocument document = null;
		try
		{
			try
			{
				String s_file = "";
				s_file = s_path;
				document = PDDocument.load(s_file);
			}
			catch (IOException ex)
			{
				ex.printStackTrace();
				NetLogger.getInstance().addLogString("Errore nel metodo run in PrintEtichetta");
				NetLogger.getInstance().addExceptionLogString(LogType.IO_EXC, ex, "");
			}
			
			PrinterJob printJob = PrinterJob.getPrinterJob();
			
			if (printerindx != null)
			{
				PrintService[] printServices = PrinterJob.lookupPrintServices();
				for (PrintService printService : printServices)
				{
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
							NetLogger.getInstance().addLogString("Errore nel metodo run in PrintEtichetta: " + ex.getMessage());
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
					NetLogger.getInstance().addLogString("Errore nel metodo run in PrintEtichetta: " + ex.getMessage());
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
					NetLogger.getInstance().addLogString("Errore nel metodo run in PrintEtichetta: " + ex.getMessage());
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
					NetLogger.getInstance().addLogString("Errore nel metodo run in PrintEtichetta: " + ex.getMessage());
				}
			}
		}
	}
	
	private String s_printer = "";
	private String s_path = "";
}
