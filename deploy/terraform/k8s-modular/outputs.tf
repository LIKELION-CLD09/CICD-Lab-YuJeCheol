output "deployed_namespace" {
  value = module.spring_app.namespace
}

output "deployed_service" {
  value = module.spring_app.service_name
}

output "test_command" {
  value = "curl.exe -H \"Host: ${module.spring_app.ingress_host}\" http://localhost/api/version"
}