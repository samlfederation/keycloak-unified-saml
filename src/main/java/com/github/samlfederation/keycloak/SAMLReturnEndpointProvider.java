package com.github.samlfederation.keycloak;

import org.keycloak.models.KeycloakSession;
import org.keycloak.saml.validators.DestinationValidator;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resources.IdentityBrokerService;

public class SAMLReturnEndpointProvider implements RealmResourceProvider {
    private final KeycloakSession session;
    private final DestinationValidator destinationValidator;
    private final IdentityBrokerService identityBrokerService;

    public SAMLReturnEndpointProvider(KeycloakSession session, DestinationValidator destinationValidator, IdentityBrokerService identityBrokerService) {
        this.session = session;
        this.destinationValidator = destinationValidator;
        this.identityBrokerService = identityBrokerService;
    }

    @Override
    public Object getResource() {
        return new SAMLReturnEndpoint(session, destinationValidator, identityBrokerService);
    }

    @Override
    public void close() {

    }
}
