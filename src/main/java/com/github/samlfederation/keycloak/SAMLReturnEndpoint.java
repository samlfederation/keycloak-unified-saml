package com.github.samlfederation.keycloak;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.keycloak.broker.saml.SAMLEndpoint;
import org.keycloak.broker.saml.SAMLIdentityProvider;
import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.KeycloakSession;
import org.keycloak.saml.common.PicketLinkLogger;
import org.keycloak.saml.common.PicketLinkLoggerFactory;
import org.keycloak.saml.common.constants.GeneralConstants;
import org.keycloak.saml.processing.api.saml.v2.response.SAML2Response;
import org.keycloak.saml.processing.web.util.PostBindingUtil;
import org.keycloak.saml.processing.web.util.RedirectBindingUtil;
import org.keycloak.saml.validators.DestinationValidator;
import org.keycloak.services.resources.IdentityBrokerService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

@Path("saml")
public class SAMLReturnEndpoint {
    private static final PicketLinkLogger logger = PicketLinkLoggerFactory.getLogger();

    private final KeycloakSession session;
    private final DestinationValidator destinationValidator;
    private final IdentityBrokerService identityBrokerService;

    public SAMLReturnEndpoint(KeycloakSession session, DestinationValidator destinationValidator, IdentityBrokerService identityBrokerService) {
        this.session = session;
        this.destinationValidator = destinationValidator;
        this.identityBrokerService = identityBrokerService;
    }

    @GET
    public Response redirectBinding(@QueryParam(GeneralConstants.SAML_REQUEST_KEY) String samlRequest,
                                    @QueryParam(GeneralConstants.SAML_RESPONSE_KEY) String samlResponse,
                                    @QueryParam(GeneralConstants.SAML_ARTIFACT_KEY) String samlArt,
                                    @QueryParam(GeneralConstants.RELAY_STATE) String relayState)  {
        InputStream is;
        try {
            is = RedirectBindingUtil.base64DeflateDecode(samlResponse);
        } catch (IOException e) {
            logger.samlBase64DecodingError(e);
            return null;
        }
        var endpoint = getSAMLEndpoint(is);
        if (endpoint == null) {
            // TODO handle error
            return null;
        }
        return endpoint.redirectBinding(samlRequest, samlResponse, samlArt, relayState);
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response postBinding(@FormParam(GeneralConstants.SAML_REQUEST_KEY) String samlRequest,
                                @FormParam(GeneralConstants.SAML_RESPONSE_KEY) String samlResponse,
                                @FormParam(GeneralConstants.SAML_ARTIFACT_KEY) String samlArt,
                                @FormParam(GeneralConstants.RELAY_STATE) String relayState) {
        byte[] samlBytes = PostBindingUtil.base64Decode(samlResponse);

        InputStream is = new ByteArrayInputStream(samlBytes);

        var endpoint = getSAMLEndpoint(is);
        if (endpoint == null) {
            // TODO handle error
            return null;
        }
        return endpoint.postBinding(samlRequest, samlResponse, samlArt, relayState);
    }

    private SAMLEndpoint getSAMLEndpoint(InputStream is) {
        SAML2Response response = new SAML2Response();
        String issuer;
        try {
            response.getSAML2ObjectFromStream(is);
            issuer = response.getSamlDocumentHolder().
                    getSamlDocument().
                    getElementsByTagNameNS("urn:oasis:names:tc:SAML:2.0:assertion", "Issuer").
                    toString();
        } catch (Exception e) {
            logger.samlBase64DecodingError(e);
            return null;
        }

        var idpConfig = session.identityProviders().getAllStream().
                filter(identityProviderModel -> identityProviderModel instanceof SAMLIdentityProviderConfig).
                map(identityProviderModel -> (SAMLIdentityProviderConfig)identityProviderModel).
                filter(identityProviderModel -> Objects.equals(identityProviderModel.getIdpEntityId(), issuer)).
                findFirst().
                orElse(null);
        if (idpConfig == null) {
            return null;
        }
        var idp = new SAMLIdentityProvider(session, idpConfig, destinationValidator);
        return new SAMLEndpoint(session, idp, idpConfig, identityBrokerService, destinationValidator);
    }
}
