package cucinacolorigestione;

import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.FornitoreSing;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;

/**
 * @author Paolo
 */
public class print_etichetta implements Printable
{
	protected PrinterJob pj;
	protected PageFormat pf;
	protected Font font;
	protected FontMetrics fm;
	protected Graphics graphics;
	
	public print_etichetta(String codice_prodotto, String codice_fornitore, String pos)
	{
		pj = PrinterJob.getPrinterJob();
		
		s_posizione = pos;
		s_codice_prodotto = codice_prodotto;
		s_codice_fornitore = codice_fornitore;
		Book book = new Book();
		
		pf = new PageFormat();
		
		Paper pap = new Paper();
		pap.setSize(21.0 * 72 / 2.54, 29.7 * 72 / 2.54);
		pap.setImageableArea(0, 0, pap.getWidth(), pap.getHeight());
		pf.setPaper(pap);
		
		pf.setOrientation(PageFormat.LANDSCAPE); // se la vuoi girata = LANDSCAPE
		
		book.append(this, pf, 1);
		
		pj.setPageable(book);
		
		if (pj.printDialog())
			try
			{
				pj.print();
			}
			catch (PrinterException e)
			{
				e.printStackTrace();
				NetLogger.getInstance().addLogString("Errore nel metodo print_etichette in print_etichetta: " + e.getMessage());
			}
	}
	
	public int print(Graphics graphics, PageFormat pageFormat, int pageIndex)
	{
		this.graphics = graphics;
		
		Hashtable ht = null;
		
		String s_sql =
				" SELECT ap.nome, cc.lotto "
						+ " FROM archivio_prodotti ap, prodotti_uso_cc cc "
						+ " WHERE ap.codice = cc.id_prodotto "
						+ " and cc.id_prodotto = '" + s_codice_prodotto + "' "
						+ " AND cc.codice_fornitore = '" + s_codice_fornitore + "'"
						+ " AND cc.collocazione = '" + s_posizione + "' "
						+ "ORDER BY cc.data_inserimento DESC ";
		
		Vector v_par = new Vector();
		v_par.add("nome");
		v_par.add("lotto");
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			Vector v_res = con.getResult(s_sql, v_par);
			ht = (Hashtable) v_res.get(0);
			
			con.close();
			
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo print in print_etichetta");
			NetLogger.getInstance().addExceptionLogString(LogType.SQL_EXC, ex, s_sql);
		}
		
		
		if (ht != null)
		{
			Font font = new Font("Helvetica", Font.PLAIN, 45);
			graphics.setFont(font);
			
			Metodi met = new Metodi();
			graphics.drawString((String) (ht.get("nome")), 100, 180);
			
			font = new Font("Helvetica", Font.PLAIN, 30);
			graphics.setFont(font);
			graphics.drawString("fornitore: " + FornitoreSing.getInstance(false).getFornitoreByCodice(s_codice_fornitore).getNome(), 100, 300);
			graphics.drawString("codice: " + s_codice_prodotto, 100, 350);
			graphics.drawString("lotto: " + (String) (ht.get("lotto")), 100, 400);
			graphics.drawString("data: " + met.getDataITACorrente(dbTifas), 100, 450);
		}
		
		else
		{
			//custom title, warning icon
			JOptionPane.showMessageDialog(null,
					"Non è possibile stampare l'etichetta a causa \n "
							+ " probabilmente del mancato inserimento del lotto",
					"Attenzione",
					JOptionPane.WARNING_MESSAGE);
		}
		
		if (pageIndex != 1) return Printable.PAGE_EXISTS;
		else return Printable.NO_SUCH_PAGE;
		
	}
	
	private String dbTifas = SwitchDB.getIstance().getDbTifas();
	private String s_codice_prodotto = "";
	private String s_codice_fornitore = "";
	private String s_posizione = "";
}


