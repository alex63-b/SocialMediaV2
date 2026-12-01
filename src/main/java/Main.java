import UI.Factory.StartPipeline;
import Repository.Exceptions.ConfigException;
import Repository.Exceptions.RepositoryException;
import util.factory.PropertyFactory;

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
