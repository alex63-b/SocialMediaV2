import UI.Factory.StartPipeline;
import Repository.Exceptions.ConfigException;
import Repository.Exceptions.RepositoryException;
import util.factory.PropertyFactory;



/*
 * Account 1: sifthebeautiful -> ihateloki
 * Account 2: a@b.c -> adadadad
 * Account 3: godofthunder -> gethelp
 * Account 4: storyholder -> ihategethelp
 * Account 5: kingofasgard -> ijailedhela
 * Account 6: knifethrower -> goodboyfenris
 */

 /**
 * This function configures the application and starts its console menu.
 * @throws ConfigException if the repository configuration is missing or invalid;
 * @throws RepositoryException if the repositories cannot be initialized;
 */
void main() {
    PropertyFactory propertyFactory = PropertyFactory.getPropertyFactory();
    Properties properties = propertyFactory.propertiesFromConfigFile("config/config.properties");
    StartPipeline newInitalizer = new StartPipeline(properties);
    newInitalizer.startGUIMenu();
}
