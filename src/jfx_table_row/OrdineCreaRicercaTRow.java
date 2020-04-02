package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class OrdineCreaRicercaTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");

    public String getCodice()
    {
	return codice.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public String getNome()
    {
	return nome.get();
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public String getFornitore()
    {
	return fornitore.get();
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore.set(fornitore);
    }
}