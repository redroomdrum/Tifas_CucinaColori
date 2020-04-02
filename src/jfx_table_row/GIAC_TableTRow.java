package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.Image;

/**
 *
 * @author t.bernasconi
 */
public class GIAC_TableTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty giacEffettiva = new SimpleStringProperty("");
    private SimpleStringProperty giacDB = new SimpleStringProperty("");
    private Image img;

    public String getCodice()
    {
	return codice.get();
    }

    public String getNome()
    {
	return nome.get();
    }

    public String getFornitore()
    {
	return fornitore.get();
    }

    public String getGiacEffettiva()
    {
	return giacEffettiva.get();
    }

    public String getGiacDB()
    {
	return giacDB.get();
    }

    public Image getImg()
    {
	return img;
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore.set(fornitore);
    }

    public void setGiacEffettiva(String giacEffettiva)
    {
	this.giacEffettiva.set(giacEffettiva);
    }

    public void setGiacDB(String giacDB)
    {
	this.giacDB.set(giacDB);
    }

    public void setImg(Image img)
    {
	this.img = img;
    }
}