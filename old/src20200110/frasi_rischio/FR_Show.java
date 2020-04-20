package frasi_rischio;

import fornitore.FornitoreSing;
import java.util.ArrayList;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import my.metodi.MachineConfig;
import my.metodi.Metodi;

/**
 *
 * @author t.bernasconi
 */
public class FR_Show extends javax.swing.JFrame
{
    public FR_Show(String s_codice_prodotto, String s_nome_fornitore)
    {
	initComponents();
	
	this.codice_prodotto = s_codice_prodotto;
        this.codice_fornitore = FornitoreSing.getInstance().getFornitoreByNome(s_nome_fornitore).getCodice();
        
        System.out.println(codice_prodotto + "." + codice_fornitore);
        
        String enable = mc.getValoreByParametro("accesso completo");
	
	if (enable == null)
	    jb_inserisci.setEnabled(false);
    }
    
    public void run()
    {
	setTableStyle();
	setDatiTable();
    }
    
    private void setTableStyle()
    {
	int dim_codice = 200;
	int dim_frase = 90;
	int dim_nota = 850;
	
	met.setLarghezzaColonna(jt_dati, dim_codice, "Codice");
	met.setLarghezzaColonna(jt_dati, dim_frase, "Tipo");
	met.setLarghezzaColonna(jt_dati, dim_nota, "Nota");
    }
    
    private void setDatiTable()
    {
	ArrayList<FR_Frasi> al_frasi = sing.getListaFrasiByCodici(codice_prodotto, 
                codice_fornitore);
	
	if (al_frasi == null)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Non sono presenti frasi di rischio associate al prodotto selezionato",
		    "",
		    JOptionPane.INFORMATION_MESSAGE);
	    
	    this.dispose();
	}
	else
	{
	    met.centerFrame(this);	
	    this.setVisible(true);
	    
	    DefaultTableModel dtm = (DefaultTableModel)jt_dati.getModel();
	    
	    for (FR_Frasi frase : al_frasi)
	    {
		Vector v_row = new Vector();
		
		v_row.add(frase.getCodice());
		v_row.add(frase.getTipo());
		
		String nota = "<html>"; 
		String nota_def = frase.getNota();
		
		if (!frase.isAttivo())
		    nota_def += " (Non più in vigore)";
		
		ArrayList<String> al_split = met.splitLineText(nota_def, 400);
		
		for (int i = 0; i < al_split.size(); i++)
		{
		    if (i == 0)
			nota += al_split.get(i);
		    else
			nota += "<br/>" + al_split.get(i);
		}
		
		nota += "</html>";
		
		v_row.add(nota);
		
		dtm.addRow(v_row);
	    }
	    
	    met.updateRowHeights(jt_dati);
	}
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jt_dati = new javax.swing.JTable();
        jb_inserisci = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Indicazioni di pericolo e consigli");
        setMinimumSize(new java.awt.Dimension(1200, 600));
        setResizable(false);

        jt_dati.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        jt_dati.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Codice", "Tipo", "Nota"
            }
        )
        {
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        }
    );
    jt_dati.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
    jt_dati.setRowHeight(30);
    jScrollPane1.setViewportView(jt_dati);

    jb_inserisci.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
    jb_inserisci.setText("MODIFICA");
    jb_inserisci.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mousePressed(java.awt.event.MouseEvent evt) {
            jb_inserisciMousePressed(evt);
        }
    });

    javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(layout.createSequentialGroup()
            .addContainerGap()
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1180, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jb_inserisci, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
            .addContainerGap()
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 522, Short.MAX_VALUE)
            .addGap(18, 18, 18)
            .addComponent(jb_inserisci)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_inserisciMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jb_inserisciMousePressed
        // TODO add your handling code here:
        if (!jb_inserisci.isEnabled())
	    return;
	
        FR_InserisciFrasi fr = new FR_InserisciFrasi(codice_prodotto, codice_fornitore);
    }//GEN-LAST:event_jb_inserisciMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton jb_inserisci;
    private javax.swing.JTable jt_dati;
    // End of variables declaration//GEN-END:variables

    private FR_Sing sing = FR_Sing.getInstance();
    private String codice_prodotto = "";
    private String codice_fornitore = "";
    private Metodi met = new Metodi();
    private MachineConfig mc = MachineConfig.getInstanceData();
}