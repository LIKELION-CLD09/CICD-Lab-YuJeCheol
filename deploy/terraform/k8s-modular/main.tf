locals {
  env          = terraform.workspace
  env_replicas = terraform.workspace == "prod" ? 3 : 1
}

module "spring_app" {
  source = "./modules/app"

  namespace    = "tf-app-${local.env}"
  app_name     = var.app_name
  image        = var.image
  replicas     = local.env_replicas
  app_version  = "v1-${local.env}"
  ingress_host = "${local.env}.tf.localhost"

  db_password         = var.db_password
  seed_admin_password = var.seed_admin_password
  seed_user_password  = var.seed_user_password
  jwt_secret          = var.jwt_secret
}