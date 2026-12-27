terraform {
  required_version = ">= 1.5.0"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "4.7.0"
    }
  }

  backend "local" {}
}

provider "docker" {
  host = "unix:///var/run/docker.sock"
}

resource "docker_image" "busybox" {
  name         = "busybox:1.37"
  keep_locally = true
}

resource "docker_container" "healthcheck" {
  name    = "gestionprojets-terraform-healthcheck"
  image   = docker_image.busybox.image_id
  restart = "unless-stopped"

  memory      = 32
  memory_swap = 64

  command = [
    "sh", "-c",
    "while true; do date; wget -q -T 10 -O /dev/null http://192.168.33.10:30080/ && echo 'Frontend: OK' || echo 'Frontend: ERROR'; wget -q -T 10 -O /dev/null http://192.168.33.10:30081/entreprise/all && echo 'Backend: OK' || echo 'Backend: ERROR'; sleep 60; done"
  ]
}
