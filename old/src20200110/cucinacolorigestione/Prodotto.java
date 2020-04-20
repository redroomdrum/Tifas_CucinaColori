package cucinacolorigestione;

public class Prodotto 
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private boolean uso = true;
    private String data_fine_uso_manuale = null;

    public String getCodice()
    {
        return codice;
    }

    public void setCodice(String codice)
    {
        this.codice = codice;
    }

    public String getNome()
    {
        return nome;
    }

    public void setNome(String nome)
    {
        this.nome = nome;
    }

    public String getFornitore()
    {
        return fornitore;
    }

    public void setFornitore(String fornitore) 
    {
        this.fornitore = fornitore;
    }
    
    public boolean getUso()
    {
        return uso;
    }

    public void setUso(boolean uso) 
    {
        this.uso = uso;
    }

    public String getDataFineUsoManuale() {
        return data_fine_uso_manuale;
    }

    public void setDataFineUsoManuale(String data_fine_uso_manuale) {
        this.data_fine_uso_manuale = data_fine_uso_manuale;
    }
    
    
}