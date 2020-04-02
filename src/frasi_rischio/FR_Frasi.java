package frasi_rischio;

/**
 *
 * @author t.bernasconi
 */
public class FR_Frasi 
{
    private String codice = "";
    private String tipo = "";
    private String nota = "";
    private boolean attivo = false;

    public String getCodice()
    {
	return codice;
    }

    public void setCodice(String codice)
    {
	this.codice = codice;
    }

    public String getTipo()
    {
	return tipo;
    }

    public void setTipo(String tipo)
    {
	this.tipo = tipo;
    }

    public String getNota()
    {
	return nota;
    }

    public void setNota(String nota)
    {
	this.nota = nota;
    }

    public boolean isAttivo()
    {
	return attivo;
    }

    public void setAttivo(boolean attivo)
    {
	this.attivo = attivo;
    }
}