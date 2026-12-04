package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Controller.IocConstructor;
import org.hibernate.AnnotationException;

import java.lang.reflect.Constructor;
import java.util.ArrayList;

public class ControllerFactory
{
    private final Configuration applicationConfiguration;

    public ControllerFactory(Configuration configuration)
    {
        this.applicationConfiguration = configuration;
    }

    /// Method to create controller(s) with default constructors.  TODO: Lookup dependency injection framework
    /// @param type Class type for the controller
    /// @return Initialized controller of type IYoutubeArchiverController
    /// @param <T> Type of controller
    /// @throws Exception Unable to construct type, or the configuration was not yet set (see SetConfiguration)
    public <T extends IYoutubeArchiverController> IYoutubeArchiverController CreateController(Class<?> type) throws Exception
    {
        if (applicationConfiguration == null)
            throw new Exception("Application configuration not yet set");

        Constructor<?> parameterlessCtor = null;
        Constructor<?> injectableCtor = null;

        try
        {
            for (var constructor : type.getConstructors())
            {
                if (injectableCtor == null && constructor.isAnnotationPresent(IocConstructor.class))
                    injectableCtor = constructor;

                else if (injectableCtor != null && constructor.isAnnotationPresent(IocConstructor.class))
                    throw new AnnotationException("Cannot have more than one IocConstructor attibute per class:  " + constructor.getName());

                if (parameterlessCtor == null && constructor.getParameterTypes().length == 0)
                    parameterlessCtor = constructor;

                else if (parameterlessCtor != null && constructor.getParameterTypes().length == 0)
                    throw new AnnotationException("Cannot have more than one parameterless constructor: " + constructor.getName());
            }

            // Favor Annotated Constructor
            if (injectableCtor != null)
            {
                var injectedTypes = injectableCtor.getParameterTypes();
                var parameters = new ArrayList<Object>();

                // Fetch parameters
                for (Class<?> parameterType : injectedTypes)
                {
                    if (!IocContainer.Has(parameterType))
                        throw new RuntimeException(String.format("Injectable type not found for constructor %1s:  %2s", injectableCtor.getName(), parameterType.getName()));

                    parameters.add(IocContainer.Get(parameterType));
                }

                // Create Object!
                return (T)injectableCtor.newInstance(parameters.toArray());
            }
            else if (parameterlessCtor != null)
            {
                return (T)parameterlessCtor.newInstance(new Object[]{});
            }
            else
                throw new AnnotationException("Must have one parameterless constructor or one annotated @IocConstructor constructor to use ControllerFactory");
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error constructing (controller) type:  " + type.getName(), e));
            throw e;
        }
    }
}
