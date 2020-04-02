/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cucinacolorigestione;

/**
 *
 * @author Paolo
 */

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

public class archivioAS {
	public static void main(String[] args) {
             String dbTifas = SwitchDB.getIstance().getDbTifas();
                Vector v_colori = new Vector();
		try {
			BufferedReader reader = new BufferedReader(new FileReader("2014.csv"));
                        String line = reader.readLine();
                        ConnessionePG con = new ConnessionePG(dbTifas);
                        
                        
                        
                        while(line!=null) {
                            boolean b_ok = true;
                            line = reader.readLine();
                            String s_codice= "";
                            String s_nome = "";
                            String s_qta_as = "";
                            double d_qta_as = 0.0;
                                
                                Hashtable ht = new Hashtable();
                                try{
                                    s_codice = line.split(";")[0].trim();
                                    s_nome = line.split(";")[1].trim();
                                    s_qta_as = line.split(";")[6].trim();
                                    s_qta_as = s_qta_as.replace(".","");
                                    s_qta_as = s_qta_as.replace(",",".");
                                    d_qta_as  = Double.parseDouble(s_qta_as);
                                }
                                catch(java.lang.NullPointerException ex ){
                                    b_ok = false;
                                }
                                catch(java.lang.ArrayIndexOutOfBoundsException e){
                                    b_ok = false;
                                }
                                                                
                                catch(java.lang.NumberFormatException e){
                                    d_qta_as = 0.0;
                                }

                                
                                if (b_ok = true){
                                  //  double d_qta_as = Double.parseDouble(s_qta_as);

                                    ht.put("codice", s_codice);
                                    ht.put("nome", s_nome);
                                    ht.put("qta as", d_qta_as);
                                   
                                    
                                    System.out.println(s_codice + " " + s_qta_as);

                                    Vector v_par_gia = new Vector();
                                    v_par_gia.add("qta");

                                    String s_sql_qta_pc = "select sum(numero_lotti*peso_lotto)" +
                                            "from prodotti_magazzino " +
                                            " where codice_prodotto = '" + s_codice +
                                            "' group by codice_prodotto";

                                    Vector v_res_gia = con.getResult(s_sql_qta_pc, v_par_gia);
                                    if (v_res_gia.size() > 0){
                                        Hashtable ht_gia = (Hashtable) v_res_gia.get(0);
                                        String s_qta_gia = (String)ht_gia.get("qta");
                                        double d_qta_gia = Double.parseDouble(s_qta_gia);
                                        ht.put("qta pc", d_qta_gia);
                                    }
                                    
                                    String s_sql_qta_pc_uso = 
                                            "select sum(peso_lotto) "
                                            +" from prodotti_uso_cc"
                                            +" where data_inserimento > '2015-01-01' "
                                            + " and id_prodotto = '" + s_codice + "' "
                                            + " group by id_prodotto";
                                    Vector v_res_uso = con.getResult(s_sql_qta_pc_uso, v_par_gia);
                                    if (v_res_uso.size() > 0){
                                        Hashtable ht_gia = (Hashtable) v_res_uso.get(0);
                                        String s_qta_gia = (String)ht_gia.get("qta");
                                        if (s_qta_gia.equals("") == false){
                                            double d_qta_uso = Double.parseDouble(s_qta_gia);
                                            ht.put("qta pc uso", d_qta_uso);
                                        }
                                    }
                                    
                                    String s_sql_qta_pc_arr = "select sum(peso_lotto) "
                                            +" from prodotti_in"
                                            +" where data_arrivo > '2015-01-01' "
                                            + " and codice_prodotto = '" + s_codice + "' "
                                            + " group by codice_prodotto";
                                    Vector v_res_arr = con.getResult(s_sql_qta_pc_arr, v_par_gia);
                                    if (v_res_arr.size() > 0){
                                        Hashtable ht_gia = (Hashtable) v_res_arr.get(0);
                                        String s_qta_gia = (String)ht_gia.get("qta");
                                        if (s_qta_gia.equals("") == false){
                                            double d_qta_uso = Double.parseDouble(s_qta_gia);
                                            ht.put("qta pc arr", d_qta_uso);
                                        }
                                    }
                                    
                                    String s_sql_qta_pc_silos = "select id_progr_cc "
                                            +" from archivio_prodotti"
                                            +" where  codice = '" + s_codice + "' ";
                                    Vector v_res_silos = con.getResult(s_sql_qta_pc_silos, v_par_gia);
                                    if (v_res_silos.size() > 0){
                                        Hashtable ht_gia = (Hashtable) v_res_silos.get(0);
                                        String s_qta_gia = (String)ht_gia.get("qta");
                                        if (s_qta_gia.equals("") == false){
                                            int u_qta_uso = Integer.parseInt(s_qta_gia);
                                            ht.put("pres silos", u_qta_uso);
                                        }
                                    }
                                    
                                    v_colori.add(ht);
/*                                  
                                    
                                    
                                }
                                catch(ArrayIndexOutOfBoundsException e){
                                    System.out.println(e.getMessage() + " - " + line);
                                }
                                catch(java.lang.NumberFormatException e){
                                    System.out.println(e.getMessage()+ " - " + line);
*/
                                
                            }
                            
                        
                        }
                        con.close();
                } catch (SQLException ex) {
                        Logger.getLogger(archivioAS.class.getName()).log(Level.SEVERE, null, ex);
                    }

			
		 catch (FileNotFoundException e) {
			e.printStackTrace();
                 }
		 catch (IOException e) {
			e.printStackTrace();
		}
                
                Workbook wb = new SXSSFWorkbook();
                Sheet sh = wb.createSheet();

                int i_id = 1;
                int i_riga = 0;

                String s_tot_test = "";
                Row row = null;

                for (int i = 0; i < v_colori.size(); i++){
                    row = sh.createRow(i);
                    Hashtable ht = (Hashtable) v_colori.get(i);
                    Cell c_int = row.createCell(0,CellStyle.ALIGN_LEFT);
                    c_int.setCellValue((String)ht.get("codice")); 
                    
                    Cell c_nome = row.createCell(1,CellStyle.ALIGN_LEFT);
                    c_nome.setCellValue((String)ht.get("nome")); 
                    
                    Cell c_qta_as = row.createCell(2,CellStyle.ALIGN_LEFT);
                    
                        if (ht.get("qta as") != null){
                            c_qta_as.setCellValue((double)ht.get("qta as")); 
                        }
                    
                    
                    Cell c_qta_pc = row.createCell(4,CellStyle.ALIGN_LEFT);
                    if (ht.get("qta pc") != null)
                        c_qta_pc.setCellValue((double)ht.get("qta pc")); 
                    
                    Cell c_qta_uso = row.createCell(5,CellStyle.ALIGN_LEFT);
                    if (ht.get("qta pc uso") != null)
                        c_qta_uso.setCellValue((double)ht.get("qta pc uso")); 
                    
                    Cell c_qta_arr = row.createCell(6,CellStyle.ALIGN_LEFT);
                    if (ht.get("qta pc arr") != null)
                        c_qta_arr.setCellValue((double)ht.get("qta pc arr")); 
                    
                    Cell c_silos = row.createCell(7,CellStyle.ALIGN_LEFT);
                    if (ht.get("pres silos") != null)
                        if ((int)ht.get("pres silos") > 0)
                            c_silos.setCellValue(12.5); 
                    
                    Cell c_man = row.createCell(8,CellStyle.ALIGN_LEFT);
                    c_man.setCellValue(12.5); 
                }
                
                try{
                    FileOutputStream fileOut = new FileOutputStream("2014_mod.xlsx");

                    wb.write(fileOut);
                    fileOut.close();
                }
                catch (IOException e){}
                File f_lab = new File("2014_mod.xlsx");
                Win32Launcher wl = new Win32Launcher(f_lab);
            }
	
}