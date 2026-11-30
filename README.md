# Travel Route Planner — Multi-Agent Learning Project

This is an educational project demonstrating a multi-agent application that solves the task of planning travel itineraries. Multiple agents collaborate to build an optimal travel route based on user preferences, constraints, and available points of interest.

The main goal is to explore multi-agent architectures and agent collaboration patterns, not to provide a production-ready service.

### Reference Documentation

### Guides

### API Documentation

The HTTP API is exposed through Spring Integration inbound gateways
(HttpRequestHandlingMessagingGateway), not @RestController classes.
Springdoc cannot discover such endpoints automatically, so the OpenAPI
model is built explicitly by OpenApiConfiguration, which extends
AbstractOpenApiDocConfigurer.

#### How it works

- Each endpoint is described by a RequestMapping bean declared in
  HttpEndpointsConfiguration (path, HTTP method, consumes, produces).
- OpenApiConfiguration injects the required RequestMapping beans by
  name via @Qualifier and passes them to
  AbstractOpenApiDocConfigurer.documentGateway(...) together with the
  request and response payload types.
- documentGateway(...) registers the request/response schemas (including
  nested referenced schemas) and attaches the resulting operations to the
  OpenAPI model.
- consumes and produces are taken from the RequestMapping; if they
  are not set, both fall back to application/json.

#### Configuration

Both springdoc endpoints are disabled by default and controlled by a single
environment variable, API_DOCS_ENABLED (see application.yaml):

`yaml
springdoc:
api-docs:
enabled: ${API_DOCS_ENABLED:false}
swagger-ui:
enabled: ${API_DOCS_ENABLED:false}