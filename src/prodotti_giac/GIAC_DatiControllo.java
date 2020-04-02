package prodotti_giac;

/**
 *
 * @author t.bernasconi
 */
public class GIAC_DatiControllo 
{
    private String codiceProdotto = "";
    private String nomeProdotto = "";
    private String fornitore = "";
    private int giacControllo = 0;
    private int giacDB = 0;
    private String tsControllo = "";
    private int mese = -1;
    private int anno = 0;

    public String getCodiceProdotto()
    {
	return codiceProdotto;
    }

    public void setCodiceProdotto(String codiceProdotto)
    {
	this.codiceProdotto = codiceProdotto;
    }

    public String getNomeProdotto()
    {
	return nomeProdotto;
    }

    public void setNomeProdotto(String nomeProdotto)
    {
	this.nomeProdotto = nomeProdotto;
    }

    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }

    public int getGiacControllo()
    {
	return giacControllo;
    }

    public void setGiacControllo(int giacControllo)
    {
	this.giacControllo = giacControllo;
    }

    public int getGiacDB()
    {
	return giacDB;
    }

    public void setGiacDB(int giacDB)
    {
	this.giacDB = giacDB;
    }

    public String getTsControllo()
    {
	return tsControllo;
    }

    public void setTsControllo(String tsControllo)
    {
	this.tsControllo = tsControllo;
    }

    public int getMese()
    {
	return mese;
    }

    public void setMese(int mese)
    {
	this.mese = mese;
    }

    public int getAnno()
    {
	return anno;
    }

    public void setAnno(int anno)
    {
	this.anno = anno;
    }
}