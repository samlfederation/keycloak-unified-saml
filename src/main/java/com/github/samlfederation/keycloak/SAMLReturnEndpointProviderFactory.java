package com.github.samlfederation.keycloak;

import org.keycloak.Config;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.saml.validators.DestinationValidator;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resource.RealmResourceProviderFactory;
import org.keycloak.services.resources.IdentityBrokerService;

public class SAMLReturnEndpointProviderFactory implements RealmResourceProviderFactory {
    private static final String ID = "saml-return";

    private final DestinationValidator destinationValidator;
    private final IdentityBrokerService identityBrokerService;

    public SAMLReturnEndpointProviderFactory(DestinationValidator destinationValidator, IdentityBrokerService identityBrokerService) {
        this.destinationValidator = destinationValidator;
        this.identityBrokerService = identityBrokerService;
    }

    @Override
    public RealmResourceProvider create(KeycloakSession keycloakSession) {
        return new SAMLReturnEndpointProvider(
                keycloakSession,
                destinationValidator,
                identityBrokerService
        );
    }

    @Override
    public void init(Config.Scope scope) {

    }

    @Override
    public void postInit(KeycloakSessionFactory keycloakSessionFactory) {

    }

    @Override
    public void close() {

    }

    @Override
    public String getId() {
        return ID;
    }
}
