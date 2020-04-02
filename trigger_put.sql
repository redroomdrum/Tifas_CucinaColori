CREATE TRIGGER put_ordine 
AFTER INSERT ON prodotti_uso_cc 
 FOR EACH ROW EXECUTE PROCEDURE put_ordine(); 