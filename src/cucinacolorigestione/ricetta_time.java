package cucinacolorigestione;

import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.MetodiAS;
import my.metodi.SwitchDB;
import sing.ListaProdottiSing;

import java.awt.*;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Paolo
 */
public class ricetta_time extends javax.swing.JFrame {

    public ricetta_time() {
        initComponents();
        met.centerFrame(this);
        this.setVisible(true);
        this.toFront();
        selOk();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jt_ok = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jt_ok.setFont(new java.awt.Font("Trebuchet MS", 0, 18)); // NOI18N
        jt_ok.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jt_okFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                jt_okFocusLost(evt);
            }
        });
        jt_ok.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jt_okKeyPressed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Pesatura ricette");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jt_ok)
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(181, 181, 181)
                .addComponent(jLabel1)
                .addContainerGap(496, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(33, 33, 33)
                .addComponent(jt_ok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(57, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jt_okFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jt_okFocusGained
       selOk();
    }//GEN-LAST:event_jt_okFocusGained

    private void jt_okFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jt_okFocusLost
        
        deselOk();
    }//GEN-LAST:event_jt_okFocusLost

    private void jt_okKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jt_okKeyPressed
        
        if(evt.getKeyCode() == 10){
            String s_code = jt_ok.getText();
            
            System.out.println(s_code);
            
            String s_et = "";
            
            try {
                ConnessionePG conPG = new ConnessionePG(dbTifas);
                
                String s_data = met.getTimestampNow("all");
                
                //s_data = "2016-10-4 18:26:17";
                
                String s_barcode = jt_ok.getText();
                
                String s_sql_update = 
                        "UPDATE avanzamento SET pesata = now()"
                        + "  WHERE id_tintura = " + s_code;
                System.out.println(s_sql_update);
                conPG.update(s_sql_update);
                
                s_sql_update = 
                        "UPDATE lavorazione_tintura SET data_pesatura_ricetta = '" + s_data +
                        "' WHERE id_tintura = " + s_code;
                conPG.update(s_sql_update);
                // sql codici ricetta ordinati
                
                String s_sql_codici = 
                        "select prodotto_codice "
                        + "from  tint2prod_3 t, archivio_prodotti ap "
                        + " where "
                       // + " a.id_tintura = t.tintura_numero "
                        + "  ap.codice = t.prodotto_codice "
                        + " and uso = 'true' "
                        + " and tipo = 'colorante' "
                        + " and tintura_numero = " + s_barcode ;
                
               // s_sql_codici = s_sql_codici + " and ( normativa like '%C%T%W%') ";
                   System.out.println(s_sql_codici);     
                        
                s_sql_codici = s_sql_codici +
                         " order by parte, fase, ordine_prod";
                
                
                
                System.out.println(s_sql_codici);
                Vector v_par_codici = new Vector();
                v_par_codici.add("codice");
                
                Vector v_res_codice = conPG.getResult(s_sql_codici, v_par_codici);
                
                for (int i = 0; i < v_res_codice.size(); i++){
                    Hashtable ht_temp = (Hashtable) v_res_codice.get(i);
                    String s_codice = (String) ht_temp.get("codice");
                    
                    Vector v_par_lotto = new Vector();
                    v_par_lotto.add("nome");
                    v_par_lotto.add("lotto");
                    
                    Vector v_par_nome = new Vector();
                    v_par_nome.add("nome");
                    
                    String s_sql_lotto_silos = 
                            "select nome_comune, lotto " +
                            " from archivio_prodotti a, prodotti_uso_cc c " +
                            " where a.codice = c.id_prodotto " +
                            " and a.codice = '" + s_codice + "' " +
                            " and collocazione = 'Silos' " +
                            " and tipo = 'colorante' " +
                            " and uso = 'true' " +
                            " and c.data_inserimento < '" + s_data + "' " +
                            " order by c.data_inserimento DESC ";
                    
                    String s_sql_lotto_manuale = 
                            "select nome_comune, lotto " +
                            " from archivio_prodotti a, prodotti_uso_cc c " +
                            " where a.codice = c.id_prodotto " +
                            " and a.codice = '" + s_codice + "' " +
                            " and collocazione = 'Manuale' " +
                            " and tipo = 'colorante' " +
                            " and uso = 'true' " +
                            " and c.data_inserimento < '" + s_data + "' " +
                            " order by c.data_inserimento DESC ";
                    
                    String s_sql_lotto_cisterna = 
                            "select nome_comune, lotto " +
                            " from archivio_prodotti a, prodotti_uso_cc c " +
                            " where a.codice = c.id_prodotto " +
                            " and a.codice = '" + s_codice + "' " +
                            " and collocazione = 'Cisterna' " +
                            " and uso = 'true' " +
                            " and tipo = 'colorante' " +
                            " and c.data_inserimento < '" + s_data + "' " +
                            " order by c.data_inserimento DESC ";
                    
                    String s_sql_nome_colorante = 
                            "select nome_comune " +
                            " from archivio_prodotti " +
                            " where codice = '" + s_codice + "' " ;
                    
                    System.out.println(s_sql_lotto_silos);
                    System.out.println(s_sql_lotto_manuale);
                    System.out.println(s_sql_lotto_cisterna);
                    System.out.println(s_sql_nome_colorante);
                    
                    
                    boolean b_nome = false;
                    Vector v_res_lotto = new Vector();
                    Vector v_res_nome = conPG.getResult(s_sql_nome_colorante, v_par_nome);
                    Hashtable ht_nome = (Hashtable) v_res_nome.get(0);
                    
                    s_et = s_et + "///" +  ht_nome.get("nome") + "";
                    
                    try{
                        v_res_lotto = conPG.getResult(s_sql_lotto_silos, v_par_lotto);
                        Hashtable ht = (Hashtable) v_res_lotto.get(0);
                        s_et = s_et + "///   silos: " + ht.get("lotto") + "";
                        b_nome = true;
                    }
                    catch(java.lang.ArrayIndexOutOfBoundsException e){}  
                    
                    
                    if (lp.isEliminatoLottoManuale(s_codice) == false){
                        try{
                            v_res_lotto = conPG.getResult(s_sql_lotto_manuale, v_par_lotto);
                            Hashtable ht = (Hashtable) v_res_lotto.get(0);
                            s_et = s_et + "///   manuale: " + ht.get("lotto");
                            b_nome = true;
                        }
                        catch(java.lang.ArrayIndexOutOfBoundsException e){}  
                    }
                        
                    try{
                        v_res_lotto = conPG.getResult(s_sql_lotto_cisterna, v_par_lotto);
                        Hashtable ht = (Hashtable) v_res_lotto.get(0);
                        s_et = s_et + "///   cisterna: " + ht.get("lotto");
                        b_nome = true;
                    }
                    catch(java.lang.ArrayIndexOutOfBoundsException e){}  
                    
                    
                    if (b_nome == false){
                        s_et = s_et + ht_nome.get("nome") + "";
                        s_et = s_et + "///   lotto non disponibile";
                    }
                }
                
                conPG.close();
                
                
            jt_ok.setText("");
            print p = new print(s_et, s_barcode, s_data);
            
            } catch (SQLException ex) {
                Logger.getLogger(ricetta_time.class.getName()).log(Level.SEVERE, null, ex);
            }
            catch(NullPointerException ex){}
        }
    }//GEN-LAST:event_jt_okKeyPressed

    
   
    private void selOk(){
       jt_ok.setBackground(Color.green);
    }
    
    private void deselOk(){
        jt_ok.setBackground(Color.red);
    }
    
    private ListaProdottiSing lp = ListaProdottiSing.getInstance();
    private Metodi met = new Metodi();
    private MetodiAS metAS = new MetodiAS();
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JTextField jt_ok;
    // End of variables declaration//GEN-END:variables
}
