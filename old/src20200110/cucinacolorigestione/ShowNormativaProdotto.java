package cucinacolorigestione;

import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import my.metodi.*;

/**
 *
 * @author T.BERNASCONI
 */
public class ShowNormativaProdotto extends javax.swing.JFrame
{
    public ShowNormativaProdotto(String s_codice_prodotto, String codice_fornitore)
    {
        initComponents();
        s_codice_prod = s_codice_prodotto;
        s_codice_fornitore = codice_fornitore;
        run();
    }
    
    public void run()
    {
        boolean b = getDati();
        
        if (b){
            insertDati();
            adjustColDim();
            adjustRowHeight();
            met.centerFrame(this);
            this.setVisible(true);
        }
        else{
            JOptionPane.showMessageDialog(this,
                    "Il prodotto selezionato non è presente in "
                            + "nessuna lista di conformità.");
            this.dispose();
        }
    }
    
    private boolean getDati()
    {
        boolean out = false;
        try {
            my.metodi.ConnessionePG con = new my.metodi.ConnessionePG(dbTifas);
            String s_sql_select = ""
                    + "SELECT pnorm.nome, pnorm.anno, "
                    + "pnorm.versione, pc.valore, pval.valore, pval.testo, "
                    + " popz.valore, pval.id, pc.id  "
                    + "FROM prodotti_req_ncv pncv " //
                    + "INNER JOIN prodotti_req_normativa pnorm ON pnorm.id = pncv.id_normativa "
                    + "INNER JOIN prodotti_req_classe pc ON pncv.id_classe = pc.id " 
                    + "INNER JOIN prodotti_req_valori pval ON pncv.id_valore = pval.id "
                    + "LEFT JOIN prodotti_req_prod2opz p2o ON pncv.id_normativa = p2o.id_normativa "
                    + "AND pncv.id_classe = p2o.id_classe AND pncv.codice_prodotto = p2o.codice_prodotto  "
                    + " AND pncv.codice_fornitore = p2o.codice_fornitore "
                    + "LEFT JOIN prodotti_req_opzioni popz on popz.id = p2o.id_opzione "
                    + "WHERE pncv.codice_prodotto = '" + s_codice_prod + "' AND pncv.codice_fornitore = '" + s_codice_fornitore + "' "
		    + "UNION ALL "
		    + "SELECT pci.normativa, pci.data, pci.versione, NULL, NULL, pci.esito_text, pci.commenti, "
		    + "NULL, NULL "
		    + "FROM prodotti2controllo_icea pci "
		    + "WHERE pci.codice_prodotto = '" + s_codice_prod + "' AND pci.codice_fornitore = '" + s_codice_fornitore + "'";
            System.out.println(s_sql_select);
            Vector<Hashtable<String, String>> v_res = con.getResult(s_sql_select);
            con.close();
            
            int i_last_insert_index = -1;
            
            if (v_res.size() > 0){
                out = true;
                for (int i = 0; i < v_res.size(); i++)
                {
                    Hashtable<String, String> ht = v_res.get(i);
                    String s_normativa = ht.get("pnorm.nome");
                    
                    String s_anno = "";
                    if (ht.get("pnorm.anno") != null)
                        s_anno = ht.get("pnorm.anno");
                    
                    String s_versione = "";
                    if (ht.get("pnorm.versione") != null)
                        s_versione = ht.get("pnorm.versione");
                    
                    String s_valoreClasse = ht.get("pc.valore");
                    
                    String s_valoreVal = "";
                    if (ht.get("pval.valore") != null)
                        s_valoreVal = ht.get("pval.valore");
                    
                    String s_testoVal = "";
                    if (ht.get("pval.testo") != null)
                        s_testoVal = ht.get("pval.testo");
                    
                    String s_valoreOpz = ht.get("popz.valore");
                    String s_val_id = ht.get("pval.id");

                    if (i == 0)
                    {
                        ProdottiReqDati prd_temp = new ProdottiReqDati();

                        if (s_valoreOpz != null)
                            prd_temp.addValoreOpz(s_valoreOpz);

                        prd_temp.setAnno(s_anno);
                        prd_temp.setNormativa(s_normativa);
                        prd_temp.setTestoVal(s_testoVal);
			
			if (s_val_id != null)
			    prd_temp.setValId(Integer.parseInt(s_val_id));
			
                        prd_temp.setValoreClasse(s_valoreClasse);
                        prd_temp.setValoreVal(s_valoreVal);
                        prd_temp.setVersione(s_versione);

                        al_pr_req.add(prd_temp);
                        i_last_insert_index++;
                    }
                    else
                    {
                        ProdottiReqDati prd_temp = al_pr_req.get(i_last_insert_index);
                        
                        if (s_val_id != null && prd_temp.getValId() == Integer.parseInt(s_val_id) &&
                                prd_temp.getValoreClasse().equals(s_valoreClasse) &&
                                s_valoreOpz != null)
                        {
                            
                            prd_temp.addValoreOpz(s_valoreOpz);
                            
                            al_pr_req.remove(i_last_insert_index);
                            al_pr_req.add(prd_temp);
                        }
                        else
                        {
                            prd_temp = new ProdottiReqDati();

                            if (s_valoreOpz != null)
                                prd_temp.addValoreOpz(s_valoreOpz);

                            prd_temp.setAnno(s_anno);
                            prd_temp.setNormativa(s_normativa);
                            prd_temp.setTestoVal(s_testoVal);			    
			    
			    if (s_val_id != null)
				prd_temp.setValId(Integer.parseInt(s_val_id));
			    
                            prd_temp.setValoreClasse(s_valoreClasse);
                            prd_temp.setValoreVal(s_valoreVal);
                            prd_temp.setVersione(s_versione);

                            al_pr_req.add(prd_temp);
                            i_last_insert_index++;
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ShowNormativaProdotto.class.getName()).log(Level.SEVERE, null, ex);
        }
        return out;
    }
    
    private void insertDati()
    {
        DefaultTableModel dtm = (DefaultTableModel)jt_dati.getModel();
        
        for (ProdottiReqDati prd : al_pr_req)
        {
            Vector v_row = new Vector();
            
            if (!isElementPresent(0, prd.getNormativa()))
                v_row.add(prd.getNormativa());
            else
                v_row.add("");
                
            if (!isElementPresent(1, prd.getAnno()))
                v_row.add(prd.getAnno());
            else
                v_row.add("");
            
            if (!isElementPresent(2, prd.getVersione()))
                v_row.add(prd.getVersione());
            else
                v_row.add("");
            
            v_row.add(prd.getValoreClasse());
            
            if (prd.getValoreVal().isEmpty() == false 
                    && prd.getTestoVal().isEmpty() == false)
                v_row.add(prd.getValoreVal() + " - " + prd.getTestoVal());
            else if (prd.getValoreVal().isEmpty() == false)
                v_row.add(prd.getValoreVal());
            else if (prd.getTestoVal().isEmpty() == false)
                v_row.add(prd.getTestoVal());
            
            ArrayList<String> al = prd.getValoreOpz();
            String s_opz = "<html>";
            
            if (al.size() == 1)

                s_opz += al.get(0);
            else if (al.isEmpty())
            {
                s_opz = "";
            }
            else
            {
                for (int i = 0; i < al.size() - 1; i++)
                    s_opz += al.get(i) + "<br/>";
                
                s_opz += al.get(al.size() - 1) + "</html>";
            }
            
            v_row.add(s_opz);
            dtm.addRow(v_row);
        }
    }
    
    private boolean isElementPresent(int col, String val)
    {
        if (jt_dati.getRowCount() > 0)
            for (int i = 0; i < jt_dati.getRowCount(); i++)
            {
                String s_cell_value = jt_dati.getValueAt(i, col).toString();

                if (s_cell_value.trim().equals(val.trim()))                
                    return true;
            }
        
        return false;
    }
    
    private void adjustColDim()
    {
        int i_normativa = 220;
        int i_anno = 130;
        int i_versione = 50;
        int i_classe = 230;
        int i_conformita = 300;
        int i_opz = 200;
        
        jt_dati.getColumn("Normativa").setMinWidth(i_normativa);
        jt_dati.getColumn("Normativa").setPreferredWidth(i_normativa);
        jt_dati.getColumn("Normativa").setMaxWidth(i_normativa);
        
        jt_dati.getColumn("Anno").setMinWidth(i_anno);
        jt_dati.getColumn("Anno").setPreferredWidth(i_anno);
        jt_dati.getColumn("Anno").setMaxWidth(i_anno);
        
        jt_dati.getColumn("Versione").setMinWidth(i_versione);
        jt_dati.getColumn("Versione").setPreferredWidth(i_versione);
        jt_dati.getColumn("Versione").setMaxWidth(i_versione);
        
        jt_dati.getColumn("Classe").setMinWidth(i_classe);
        jt_dati.getColumn("Classe").setPreferredWidth(i_classe);
        jt_dati.getColumn("Classe").setMaxWidth(i_classe);
        
        jt_dati.getColumn("Conformità").setMinWidth(i_conformita);
        jt_dati.getColumn("Conformità").setPreferredWidth(i_conformita);
        jt_dati.getColumn("Conformità").setMaxWidth(i_conformita);
        
        jt_dati.getColumn("Commenti").setMinWidth(i_opz);
        jt_dati.getColumn("Commenti").setPreferredWidth(i_opz);
        jt_dati.getColumn("Commenti").setMaxWidth(i_opz);
    }
    
    private void adjustRowHeight()
    {
        for (int row = 0; row < jt_dati.getRowCount(); row++)
        {
            int rowHeight = jt_dati.getRowHeight();

            for (int column = 0; column < jt_dati.getColumnCount(); column++)
            {
                Component comp = jt_dati.prepareRenderer(jt_dati.getCellRenderer(row, column), row, column);
                
                rowHeight = Math.max(rowHeight, comp.getPreferredSize().height) + 1;
            }

            jt_dati.setRowHeight(row, rowHeight);
        }
        
        for (int column = 0; column < jt_dati.getColumnCount(); column++)
        {
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            
            centerRenderer.setVerticalAlignment(JLabel.CENTER);
            jt_dati.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jScrollPane1 = new javax.swing.JScrollPane();
        jt_dati = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jt_dati.setFont(new java.awt.Font("Monospaced", 0, 16)); // NOI18N
        jt_dati.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
            },
            new String []
            {
                "Normativa", "Anno", "Versione", "Classe", "Conformità", "Commenti"
            }
        )
        {
            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return false;
            }
        }
    );
    jt_dati.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_dati.setRowHeight(25);
    jScrollPane1.setViewportView(jt_dati);

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1145, Short.MAX_VALUE)
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 442, Short.MAX_VALUE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jt_dati;
    // End of variables declaration//GEN-END:variables
    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private String s_codice_prod = "";
    private String s_codice_fornitore = "";
    private ArrayList<ProdottiReqDati> al_pr_req = new ArrayList<>();
    private Metodi met = new Metodi();
}