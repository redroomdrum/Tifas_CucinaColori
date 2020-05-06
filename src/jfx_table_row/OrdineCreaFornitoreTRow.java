package jfx_table_row;

import fornitore.beans.Fornitore;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class OrdineCreaFornitoreTRow 
{
    private Fornitore fornitore = null;
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleBooleanProperty mail = new SimpleBooleanProperty(true);

    public Fornitore getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(Fornitore fornitore)
    {
	this.fornitore = fornitore;
    }

    public String getNome()
    {
	return nome.get();
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public SimpleBooleanProperty getMail()
    {
	return mail;
    }

    public void setMail(SimpleBooleanProperty mail)
    {
	this.mail = mail;
    }
}