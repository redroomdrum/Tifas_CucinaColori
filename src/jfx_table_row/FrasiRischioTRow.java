package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class FrasiRischioTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty tipo = new SimpleStringProperty("");
    private SimpleStringProperty nota = new SimpleStringProperty("");

    public String getCodice()
    {
	return codice.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public String getTipo()
    {
	return tipo.get();
    }

    public void setTipo(String tipo)
    {
	this.tipo.set(tipo);
    }

    public String getNota()
    {
	return nota.get();
    }

    public void setNota(String nota)
    {
	this.nota.set(nota);
    }
}