package export_prodotti;

public class EXP_Prodotto2Lotto 
{
    private String codiceProdotto = "";
    private String nomeProdotto = "";
    private String fornitore = "";
    private String numeroLotto = "";
    private int qtaLotto = 0;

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

    public String getNumeroLotto()
    {
        return numeroLotto;
    }

    public void setNumeroLotto(String numeroLotto)
    {
        this.numeroLotto = numeroLotto;
    }

    public int getQtaLotto()
    {
        return qtaLotto;
    }

    public void setQtaLotto(int qtaLotto)
    {
        this.qtaLotto = qtaLotto;
    }
}