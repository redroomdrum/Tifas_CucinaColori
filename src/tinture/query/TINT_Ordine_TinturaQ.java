package tinture.query;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import tinture.table_row.TINT_Ordine_TinturaTRow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;

public class TINT_Ordine_TinturaQ
{
		private final static String dbTifas = SwitchDB.getIstance().getDbTifas();
		private final static NetLogger netLogger = NetLogger.getInstance();
		
		public static ArrayList<TreeMap<String, String>> getDati(ArrayList<String> reparto)
		{
			String select =
					"SELECT cc.cartellino, ltp.ordine, lt.id_tintura, disp.cliente, disp.numero, art.nome_tintoria, col.colore, " +
					" col.descrizione, lt.metri, c.bagno, cc.metri, cc.metri_as, disp.id, col.num_prog, lt.id_ricetta," +
					" ltp.attivo,ltp.ordine, ltp.ts_ricetta_jigger, ltp.ts_ricetta_pesatura, ltp.ts_ricetta_scioglitura " +
					"FROM lavorazione_tintura lt "+
					"INNER JOIN car2col cc ON(cc.cartellino = lt.cartellino  ) "+
					"INNER JOIN cariche c ON(c.oid = cc.cartellino  ) "+
					"INNER JOIN sap_disp disp ON(cc.barcode = disp.id ) "+
					"INNER JOIN sap_disp2colore col ON (disp.id = col.id_disp AND cc.num_prog = col.num_prog ) " +
					"INNER JOIN sap_ddt_in ddt ON (disp.id_bolla = ddt.id ) "+
					"INNER JOIN sap_ddt_in_art dart ON (disp.num_prog_bolla = dart.num_prog  AND ddt.id = dart.id_bolla  ) "+
					"INNER JOIN sap_articolo art ON (dart.codice_articolo = art.codice) " +
					"INNER JOIN lavorazione_tintoria2fodera_ordine ltp on (lt.id_tintura = ltp.id_tintura and lt.cartellino =  ltp.carica) "+
					"WHERE cc.active = true "+
					" AND ltp.attivo = true " +
					" AND lt.reparto in " +  reparto.toString().replace("[", "(").replace("]", ")") +  " "+
					//"	AND id_ricetta <> 0 "+
					"ORDER BY ltp.ordine ASC, lt.data_tintura_fine, cc.cartellino ";
				
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(select);
				
				con.close();
				
				return al_res;
			}
			catch (SQLException e)
			{
				e.printStackTrace();
				netLogger.addExceptionLogString(LogType.SQL_EXC, e, select);
				
				return null;
			}
		}
		
		public static Boolean inserisciRecord(String id_tintura, String carica, String uLog)
		{
			String update = "INSERT INTO lavorazione_tintoria2fodera_ordine "
					+ "( id_tintura, carica, ordine, attivo, ts_ricetta_jigger, utente_ricetta_jigger )"
					+ " VALUES "
					+ "( " + id_tintura + ", " + carica + " , 99 , 'true', NOW(), '"+ uLog + "'); ";
			
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				
				con.update(update);
				con.close();
				
				return true;
			}
			catch (SQLException e)
			{
				e.printStackTrace();
				netLogger.addExceptionLogString(LogType.SQL_EXC, e, update);
				
				return false;
			}
		}
		
		public static Boolean modificaOrdine(TINT_Ordine_TinturaTRow row, String uLog)
		{
			String update = "UPDATE lavorazione_tintoria2fodera_ordine "
					+ "SET ordine = " + row.getOrdine() + " ,"
					+ "utente_ordine_aggiornamento = '" + uLog + "',"
					+ "ts_utente_ordine_aggiornamento = NOW() "
					+ "WHERE attivo = 't' "
					+ "AND carica = " + row.getCarica() + ""
					+ "AND id_tintura = " + row.getId_tint() + "";
			
			try
			{
				ConnessionePG con = new ConnessionePG(dbTifas);
				
				con.update(update);
				con.close();
				
				return true;
			}
			catch (SQLException e)
			{
				e.printStackTrace();
				netLogger.addExceptionLogString(LogType.SQL_EXC, e, update);
				
				return false;
			}

		}
	
	public static ArrayList<TreeMap<String, String>> isBarcodeTinturaEsiste(String barcode)
	{
		String sql_select = "SELECT * " +
				"FROM lavorazione_tintura " +
				"WHERE id_tintura = " + barcode + " " ;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			//return al_res != null && !al_res.isEmpty();
			return al_res ;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore update stato in isBarcodeEsistente in SAP_PassaggioStatoQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, sql_select);
			
			return null;
		}
	}
	
}
