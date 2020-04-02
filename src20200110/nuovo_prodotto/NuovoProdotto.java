package nuovo_prodotto;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

/**
 *
 * @author t.bernasconi
 */
public class NuovoProdotto extends javax.swing.JFrame
{
    public NuovoProdotto()
    {
	initComponents();
	
	setJCB(jcb_classe, sing.getListaClassi());
	setJCB(jcb_classe_chimica, sing.getListaClassiChimiche());
	setJCB(jcb_classe_spec, sing.getListaClassiSpec());
	setJCB(jcb_fornitore, sing.getListaFornitori());
	setJCB(jcb_funzione_icea, sing.getListaFunzioniICEA());
	setJCB(jcb_processo_utilizzo, sing.getListaProcessiUtilizzo());
	setJCB(jcb_stato_fisico, sing.getListaStatiFisici());
	setJCB(jcb_tipo, sing.getListaTipi());
    }
    
    public void run()
    {
	met.centerFrame(this);
	this.setVisible(true);
    }

    private void setJCB(JComboBox jcb, ArrayList<String> al_valori)
    {
	jcb.addItem("");
	
	for (String s : al_valori)
	    jcb.addItem(s);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jLabel1 = new JLabel();
        jPanel1 = new JPanel();
        jLabel2 = new JLabel();
        jtf_nome = new JTextField();
        jLabel3 = new JLabel();
        jtf_codice = new JTextField();
        jLabel4 = new JLabel();
        jcb_fornitore = new JComboBox<>();
        jLabel5 = new JLabel();
        jcb_tipo = new JComboBox<>();
        jLabel6 = new JLabel();
        jcb_classe = new JComboBox<>();
        jLabel7 = new JLabel();
        jcb_classe_spec = new JComboBox<>();
        jLabel8 = new JLabel();
        jtf_nome_comune = new JTextField();
        jLabel9 = new JLabel();
        jtf_nome_dpa90 = new JTextField();
        jLabel10 = new JLabel();
        jtf_color_index = new JTextField();
        jLabel11 = new JLabel();
        jtf_nome_color_index = new JTextField();
        jLabel12 = new JLabel();
        jcb_classe_chimica = new JComboBox<>();
        jLabel13 = new JLabel();
        jcb_stato_fisico = new JComboBox<>();
        jLabel14 = new JLabel();
        jtf_utilizzo = new JTextField();
        jtf_funzione = new JTextField();
        jLabel15 = new JLabel();
        jLabel16 = new JLabel();
        jcb_processo_utilizzo = new JComboBox<>();
        jLabel17 = new JLabel();
        jcb_funzione_icea = new JComboBox<>();
        jLabel18 = new JLabel();
        jScrollPane1 = new JScrollPane();
        jta_note = new JTextArea();
        jb_inserisci = new JButton();
        jb_annulla = new JButton();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(919, 524));
        setResizable(false);

        jLabel1.setFont(new Font("Verdana", 1, 18)); // NOI18N
        jLabel1.setText("Inserimento nuovo prodotto");

        jPanel1.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));

        jLabel2.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel2.setText("Nome:");

        jtf_nome.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel3.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel3.setText("Codice:");

        jtf_codice.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel4.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel4.setText("Fornitore:");

        jcb_fornitore.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel5.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel5.setText("Tipo:");

        jcb_tipo.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel6.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel6.setText("Classe:");

        jcb_classe.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel7.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel7.setText("Classe specifica:");

        jcb_classe_spec.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel8.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel8.setText("Nome comune:");

        jtf_nome_comune.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel9.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel9.setText("Nome DPA90:");

        jtf_nome_dpa90.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel10.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel10.setText("Color Index:");

        jtf_color_index.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel11.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel11.setText("Nome Color Index:");

        jtf_nome_color_index.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel12.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel12.setText("Classe chimica:");

        jcb_classe_chimica.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel13.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel13.setText("Stato fisico:");

        jcb_stato_fisico.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel14.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel14.setText("Utilizzo:");

        jtf_utilizzo.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jtf_funzione.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel15.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel15.setText("Funzione:");

        jLabel16.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel16.setText("Processo utilizzo:");

        jcb_processo_utilizzo.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel17.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel17.setText("Funzione ICEA:");

        jcb_funzione_icea.setFont(new Font("Verdana", 0, 14)); // NOI18N

        jLabel18.setFont(new Font("Verdana", 0, 14)); // NOI18N
        jLabel18.setText("Note:");

        jta_note.setColumns(20);
        jta_note.setRows(5);
        jScrollPane1.setViewportView(jta_note);

        jb_inserisci.setFont(new Font("Verdana", 1, 16)); // NOI18N
        jb_inserisci.setText("INSERISCI");
        jb_inserisci.setCursor(new Cursor(Cursor.HAND_CURSOR));
        jb_inserisci.addMouseListener(new MouseAdapter()
        {
            public void mousePressed(MouseEvent evt)
            {
                jb_inserisciMousePressed(evt);
            }
        });

        jb_annulla.setFont(new Font("Verdana", 1, 16)); // NOI18N
        jb_annulla.setText("Annulla");
        jb_annulla.setCursor(new Cursor(Cursor.HAND_CURSOR));
        jb_annulla.addMouseListener(new MouseAdapter()
        {
            public void mousePressed(MouseEvent evt)
            {
                jb_annullaMousePressed(evt);
            }
        });

        GroupLayout jPanel1Layout = new GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jtf_nome_comune, GroupLayout.PREFERRED_SIZE, 300, GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel9)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jtf_nome_dpa90))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jtf_codice, GroupLayout.PREFERRED_SIZE, 100, GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel2, GroupLayout.PREFERRED_SIZE, 52, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jtf_nome, GroupLayout.PREFERRED_SIZE, 300, GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 53, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_tipo, GroupLayout.PREFERRED_SIZE, 170, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel6)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_classe, GroupLayout.PREFERRED_SIZE, 170, GroupLayout.PREFERRED_SIZE)
                                .addGap(52, 52, 52)))
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_classe_spec, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_fornitore, GroupLayout.PREFERRED_SIZE, 220, GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jtf_color_index, GroupLayout.PREFERRED_SIZE, 160, GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_classe_chimica, GroupLayout.PREFERRED_SIZE, 170, GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(113, 113, 113)
                                .addComponent(jLabel11)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jtf_nome_color_index))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel16)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel13)
                                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jcb_stato_fisico, GroupLayout.PREFERRED_SIZE, 170, GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel14)
                                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jtf_utilizzo, GroupLayout.PREFERRED_SIZE, 219, GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jcb_processo_utilizzo, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel15)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jtf_funzione, GroupLayout.PREFERRED_SIZE, 207, GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel17)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcb_funzione_icea, GroupLayout.PREFERRED_SIZE, 263, GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1))
                    .addGroup(GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jb_annulla, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jb_inserisci, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                            .addComponent(jtf_codice)
                            .addComponent(jLabel3, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                            .addComponent(jtf_nome)
                            .addComponent(jLabel2, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel4, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jcb_fornitore, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel5, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(jcb_tipo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel6, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jcb_classe, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel7, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jcb_classe_spec, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jtf_nome_comune)
                    .addComponent(jLabel9, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jtf_nome_dpa90))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jtf_color_index)
                    .addComponent(jLabel11, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jtf_nome_color_index))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel13, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jcb_stato_fisico, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel14, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jtf_utilizzo))
                    .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jcb_classe_chimica, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jtf_funzione)
                    .addComponent(jLabel16, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jcb_processo_utilizzo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jcb_funzione_icea, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel18, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jb_inserisci)
                    .addComponent(jb_annulla))
                .addContainerGap())
        );

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel1, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jb_annullaMousePressed(MouseEvent evt)//GEN-FIRST:event_jb_annullaMousePressed
    {//GEN-HEADEREND:event_jb_annullaMousePressed
        this.dispose();
    }//GEN-LAST:event_jb_annullaMousePressed

    private void jb_inserisciMousePressed(MouseEvent evt)//GEN-FIRST:event_jb_inserisciMousePressed
    {//GEN-HEADEREND:event_jb_inserisciMousePressed
        String codice = jtf_codice.getText();
	String nome = jtf_nome.getText();
	String fornitore = jcb_fornitore.getSelectedItem() == null ? "" : jcb_fornitore.getSelectedItem().toString();
	String tipo = jcb_tipo.getSelectedItem() == null ? "" : jcb_tipo.getSelectedItem().toString();
	String classe = jcb_classe.getSelectedItem() == null ? "" : jcb_classe.getSelectedItem().toString();
	String classe_spec = jcb_classe_spec.getSelectedItem() == null ? "" : jcb_classe_spec.getSelectedItem().toString();
	String nome_comune = jtf_nome_comune.getText();
	String nome_dpa90 = jtf_nome_dpa90.getText();
	String color_index = jtf_color_index.getText();
	String nome_color_index = jtf_nome_color_index.getText();
	String classe_chimica = jcb_classe_chimica.getSelectedItem() == null ? "" : jcb_classe_chimica.getSelectedItem().toString();
	String stato_fisico = jcb_stato_fisico.getSelectedItem() == null ? "" : jcb_stato_fisico.getSelectedItem().toString();
	String utilizzo = jtf_utilizzo.getText();
	String funzione = jtf_funzione.getText();
	String processo_utilizzo = jcb_processo_utilizzo.getSelectedItem() == null ? "" : jcb_processo_utilizzo.getSelectedItem().toString();
	String funzione_icea = jcb_funzione_icea.getSelectedItem() == null ? "" : jcb_funzione_icea.getSelectedItem().toString();
	String note = jta_note.getText();
	
	if (codice == null || codice.isEmpty() ||
		nome == null || nome.isEmpty() ||
		fornitore.isEmpty() || tipo.isEmpty() ||
		classe.isEmpty() || stato_fisico.isEmpty() ||
		classe_spec.isEmpty())
	{
	    String error_message = "Alcuni campi obbligatori non sono stati compilati.\n"
		    + "I campi obbligatori sono:"
		    + "\n\t-Codice"
		    + "\n\t-Nome"
		    + "\n\t-Fornitore"
		    + "\n\t-Tipo"
		    + "\n\t-Classe"
		    + "\n\t-Classe specifica"		    
		    + "\n\t-Stato fisico";
	    
	    JOptionPane.showMessageDialog(this, 
		    error_message,
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    
	    return;
	}
	
	if (nome_comune.isEmpty())
	    nome_comune = nome;
	
	codice = getCampoCorretto(codice).toUpperCase();
	nome = getCampoCorretto(nome).toUpperCase();
	fornitore = getCampoCorretto(fornitore);
	tipo = getCampoCorretto(tipo);
	classe = getCampoCorretto(classe);
	classe_spec = getCampoCorretto(classe_spec);
	nome_comune = getCampoCorretto(nome_comune).toUpperCase();
	nome_dpa90 = getCampoCorretto(nome_dpa90) == null ? null : getCampoCorretto(nome_dpa90).toUpperCase();
	color_index = getCampoCorretto(color_index);
	nome_color_index = getCampoCorretto(nome_color_index);
	classe_chimica = getCampoCorretto(classe_chimica);
	stato_fisico = getCampoCorretto(stato_fisico);
	utilizzo = getCampoCorretto(utilizzo);
	funzione = getCampoCorretto(funzione);
	processo_utilizzo = getCampoCorretto(processo_utilizzo);
	funzione_icea = getCampoCorretto(funzione_icea);
	note = getCampoCorretto(note);
	
	Boolean b_prod_presente = sing.isProdottoPresente(codice, nome);
	
	if (b_prod_presente == null)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore imprevisto",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	    
	    return;
	}
	
	if (b_prod_presente)
	{
	    JOptionPane.showMessageDialog(this, 
		    "Esiste già un prodotto con lo stesso codice o lo stesso nome",
		    "Attenzione",
		    JOptionPane.WARNING_MESSAGE);
	    
	    return;
	}
	
	TreeMap<String, String> tm_valori = new TreeMap<>();
	
	tm_valori.put("codice", codice);
	tm_valori.put("nome", nome);
	tm_valori.put("fornitore", fornitore);
	tm_valori.put("tipo", tipo);
	tm_valori.put("classe", classe);
	tm_valori.put("classe_spec", classe_spec);
	tm_valori.put("nome_comune", nome_comune);
	tm_valori.put("nome_dpa90", nome_dpa90);
	tm_valori.put("color_index", color_index);
	tm_valori.put("nome_color_index", nome_color_index);
	tm_valori.put("class_chimica", classe_chimica);
	tm_valori.put("stato_fisico", stato_fisico);
	tm_valori.put("utilizzo", utilizzo);
	tm_valori.put("funzione", funzione);
	tm_valori.put("processo_utilizzo", processo_utilizzo);
	tm_valori.put("funzione_icea", funzione_icea);
	tm_valori.put("note", note);
	
	if (!sing.insertProdotto(tm_valori))
	    JOptionPane.showMessageDialog(this, 
		    "Si è verificato un errore imprevisto durante l'inserimento del nuovo prodotto",
		    "Errore",
		    JOptionPane.ERROR_MESSAGE);
	else
	{
	    JOptionPane.showMessageDialog(this, 
		    "Prodotto inserito correttamente nella lista dei prodotti in uso",
		    "",
		    JOptionPane.INFORMATION_MESSAGE);
	    
	    this.dispose();
	}
    }//GEN-LAST:event_jb_inserisciMousePressed

    private String getCampoCorretto(String input)
    {
	if (input == null || input.isEmpty())
	    return null;
	
	return input.trim().replaceAll(" +", " ").trim();
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JLabel jLabel1;
    private JLabel jLabel10;
    private JLabel jLabel11;
    private JLabel jLabel12;
    private JLabel jLabel13;
    private JLabel jLabel14;
    private JLabel jLabel15;
    private JLabel jLabel16;
    private JLabel jLabel17;
    private JLabel jLabel18;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
    private JLabel jLabel7;
    private JLabel jLabel8;
    private JLabel jLabel9;
    private JPanel jPanel1;
    private JScrollPane jScrollPane1;
    private JButton jb_annulla;
    private JButton jb_inserisci;
    private JComboBox<String> jcb_classe;
    private JComboBox<String> jcb_classe_chimica;
    private JComboBox<String> jcb_classe_spec;
    private JComboBox<String> jcb_fornitore;
    private JComboBox<String> jcb_funzione_icea;
    private JComboBox<String> jcb_processo_utilizzo;
    private JComboBox<String> jcb_stato_fisico;
    private JComboBox<String> jcb_tipo;
    private JTextArea jta_note;
    private JTextField jtf_codice;
    private JTextField jtf_color_index;
    private JTextField jtf_funzione;
    private JTextField jtf_nome;
    private JTextField jtf_nome_color_index;
    private JTextField jtf_nome_comune;
    private JTextField jtf_nome_dpa90;
    private JTextField jtf_utilizzo;
    // End of variables declaration//GEN-END:variables

    private String dbTifas = SwitchDB.getIstance().getDbTifas();
    private Metodi met = new Metodi();
    private Singleton sing = Singleton.getInstance();
}