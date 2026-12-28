output "namespace" { value = kubernetes_namespace.this.metadata[0].name }
output "service_name" { value = kubernetes_service.this.metadata[0].name }
output "ingress_host" { value = var.ingress_host }