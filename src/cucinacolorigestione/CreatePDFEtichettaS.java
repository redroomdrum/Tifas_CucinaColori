package cucinacolorigestione;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.Barcode39;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;
import my.metodi.ConnessionePG;
import my.metodi.MachineConfig;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CreatePDFEtichettaS
{
	public String run(ArrayList<String> al)
	{
		String s_barcode = al.get(0);
		String s_codice = al.get(1);
		String s_nome = al.get(2);
		String s_fornitore = al.get(3);
		String s_classe = al.get(4);
		String s_lotto = al.get(5);
		String s_data = al.get(6);
		String s_prev = "Prelevato da: ";
		// font
		BaseFont bf_norm = null;
		
		// conf.ini
		
		File f_dir = new File("etichette");
		
		if (!f_dir.exists())
			f_dir.mkdir();
		
		String s = "" + d.getTime();
		
		s_pathFileEtichetta = met.getSaveFolder("etichette", "CucinaColoriGestione") + "\\" + s_codice + "_" + s + ".pdf";
		
		try
		{
			bf_norm = BaseFont.createFont(BaseFont.HELVETICA, "Cp1252", false);
		}
		catch (DocumentException | IOException ex)
		{
			ex.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo run in CreatePDFEtichettaS: " + ex.getMessage());
		}
		
		try
		{
			double d_1 = 10.1 / 0.035;
			int i_1 = met.approssimaIntero(d_1, 1);
			
			double d_2 = 5.3 / 0.035;
			int i_2 = met.approssimaIntero(d_2, 1);
			
			Rectangle pagesize = new Rectangle(i_1, i_2);
			Document d = new Document(pagesize);
			
			PdfWriter writer = PdfWriter.getInstance(d,
					new FileOutputStream(s_pathFileEtichetta));
			d.open();
			PdfContentByte cb = writer.getDirectContent();
			cb.beginText();
			
			int i_start_v = 135;
			int i_pos_line_v = i_start_v;
			int i_pos_line_o_1 = 20;
			int i_pos_line_o_2 = 60;
			int i_space_v_g = 18;
			
			int i_dim_font_titoletto = 6;
			int i_dim_font_valore = 10;
			
			// codice
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"CODICE:",
					i_pos_line_o_1, i_pos_line_v, 0);
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_codice.toUpperCase(),
					i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// nome
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"NOME:",
					i_pos_line_o_1, i_pos_line_v, 0);
			
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_nome.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// fornitore
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"FORNITORE:", i_pos_line_o_1, i_pos_line_v, 0);
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_fornitore.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// classe
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"CLASSE:", i_pos_line_o_1, i_pos_line_v, 0);
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_classe.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// lotto
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"LOTTO:", i_pos_line_o_1, i_pos_line_v, 0);
			
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_lotto.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// data
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					"DATA:", i_pos_line_o_1, i_pos_line_v, 0);
			cb.setFontAndSize(bf_norm, i_dim_font_valore);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_data.toUpperCase(), i_pos_line_o_2, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// prelevato da
			cb.setFontAndSize(bf_norm, i_dim_font_titoletto);
			cb.showTextAligned(PdfContentByte.ALIGN_LEFT,
					s_prev.toUpperCase(), i_pos_line_o_1, i_pos_line_v, 0);
			
			i_pos_line_v = i_pos_line_v - i_space_v_g;
			
			// CODE 39
			if (!s_barcode.equals(""))
			{
				String s_barcode39 = s_barcode;
				
				Barcode39 code39 = new Barcode39();
				code39.setCode(s_barcode39);
				Image img_barcode = (code39.createImageWithBarcode(cb, null, null));
				
				img_barcode.getWidth();
				img_barcode.setAbsolutePosition(215, 20);
				img_barcode.setRotationDegrees(90.0f);
				cb.addImage(img_barcode);
			}
			
			File f = new File(s_pathFileEtichetta + s_barcode + ".pdf");
			cb.stroke();
			cb.endText();
			
			d.close();
			
		}
		catch (FileNotFoundException | DocumentException e)
		{
			e.printStackTrace();
			NetLogger.getInstance().addLogString("Errore nel metodo run in CreatePDFEtichettaS: " + e.getMessage());
		}
		
		return s_pathFileEtichetta;
	}
	
	public String getPathEtichetta()
	{
		return s_pathFileEtichetta;
	}
	
	public CreatePDFEtichettaS(TreeMap<String, String> tm)
	{
		ArrayList<String> al = new ArrayList<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		al.add(tm.getOrDefault("barcode", ""));
		al.add(tm.get("codice"));
		al.add(tm.get("nome"));
		al.add(tm.get("fornitore"));
		al.add(tm.get("classe"));
		al.add(tm.get("lotto"));
		//TODO: decommentare
		al.add(sdf.format(d));
		//TODO: rimuovere
		//al.add(tm.get("data"));
		
		run(al);
	}
	
	public static void main(String[] args) throws Exception
	{
		SwitchDB.getIstance().setDbTifas("tifas");
		SwitchDB.getIstance().setDbLab("laboratorio");
		SwitchDB.getIstance().setDbSap("sap");

		int oid_campione_old = 3644;
		MachineConfig.getInstance(new Metodi().getNomePC().toUpperCase(), SwitchDB.getIstance().getDbTifas(), "CucinaColoriGestione");
		TreeMap<String, String> tm_prod = getDatiProd(oid_campione_old);
		
		if (tm_prod == null)
			return;
		
		Integer oid_prel = getMaxOidPrelievo();
		
		if (oid_prel == null)
			return;
		
		oid_prel += 1;
		
		if (!updateRowPrelievo(oid_campione_old, oid_prel))
			return;
		
		tm_prod.put("barcode", oid_prel.toString());
		
		CreatePDFEtichettaS cp = new CreatePDFEtichettaS(tm_prod);
		PrintEtichetta pe = new PrintEtichetta();
		
		pe.setPrinter(MachineConfig.getInstanceData().
				getValoreByParametro("nome stampante etichette"));
		pe.setPath(cp.getPathEtichetta());
		pe.run();
	}
	
	private static boolean updateRowPrelievo(int barcode_old, int barcode_new) throws Exception
	{
		ConnessionePG con = new ConnessionePG(SwitchDB.getIstance().getDbTifas());
		String sql_update = "UPDATE prodotti_prelievi " +
				"SET oid = " + barcode_new + " " +
				"WHERE oid = " + barcode_old;
		
		con.update(sql_update);
		con.close();
		
		return true;
	}
	
	private static Integer getMaxIdTifas()
	{
		String select_oid = "SELECT MAX(oid) FROM prodotti_prelievi";
		
		try
		{
			ConnessionePG con = new ConnessionePG(SwitchDB.getIstance().getDbTifas());
			Vector<String> v_par = new Vector<>();
			
			v_par.add("id");
			
			Vector<Hashtable<String, String>> v_res_id = con.getResult(select_oid, v_par);
			
			int i_out = Integer.parseInt(v_res_id.get(0).get("id"));
			
			con.close();
			
			return i_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			
			return null;
		}
	}
	
	private static Integer getMaxIdLab()
	{
		String select_oid = "SELECT MAX(id) FROM campione_prodotto";
		
		try
		{
			ConnessionePG con = new ConnessionePG(SwitchDB.getIstance().getDbLab());
			Vector<String> v_par = new Vector<>();
			
			v_par.add("id");
			
			Vector<Hashtable<String, String>> v_res_id = con.getResult(select_oid, v_par);
			
			int i_out = Integer.parseInt(v_res_id.get(0).get("id"));
			
			con.close();
			
			return i_out;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			
			return null;
		}
	}
	
	private static Integer getMaxOidPrelievo() throws Exception
	{
		Integer id_tifas = getMaxIdTifas();
		Integer id_lab = getMaxIdLab();
		
		if (id_tifas == null || id_lab == null)
			return null;
		
		int i_out;
		
		if (id_tifas > id_lab)
			i_out = id_tifas + 1;
		else
			i_out = id_lab + 1;
		
		return i_out;
	}
	
	private static TreeMap<String, String> getDatiProd(int id_campione) throws Exception
	{
		ConnessionePG con = new ConnessionePG(SwitchDB.getIstance().getDbTifas());
		String sql_select = "SELECT ap.codice, ap.nome, f.nome, ap.classe, pp.lotto, pp.data " +
				"FROM archivio_prodotti ap, archivio_prodotti2fornitore ap2f, fornitore f, prodotti_prelievi pp " +
				"WHERE ap.codice = ap2f.codice_prodotto " +
				"AND ap2f.codice_fornitore = f.codice " +
				"AND pp.id_prodotto = ap2f.codice_prodotto " +
				"AND pp.codice_fornitore = ap2f.codice_fornitore " +
				"AND pp.oid = " + id_campione + " " +
				// MG  archivio_prodotti2fornitore   
				"AND ap2f.attivo = 't'";
		ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
		
		con.close();
		
		if (al_res == null || al_res.size() != 1)
			return null;
		
		TreeMap<String, String> tm_data = al_res.get(0);
		TreeMap<String, String> tm_out = new TreeMap<>();
		
		tm_out.put("codice", tm_data.get("ap.codice"));
		tm_out.put("nome", tm_data.get("ap.nome"));
		tm_out.put("fornitore", tm_data.get("f.nome"));
		tm_out.put("classe", tm_data.get("ap.classe").toUpperCase());
		tm_out.put("lotto", tm_data.get("pp.lotto"));
		tm_out.put("data", tm_data.get("pp.data").split("\\.")[0]);
		
		return tm_out;
	}
	
	Date d = new Date();
	Metodi met = new Metodi();
	
	private String s_pathFileEtichetta = "";
}