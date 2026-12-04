import { useEffect, useRef } from 'react'
import * as THREE from 'three'

const flowDefinitions = [
  {
    start: new THREE.Vector3(-1.75, -0.55, 0),
    control: new THREE.Vector3(-0.75, 0.88, 0.1),
    end: new THREE.Vector3(0, 0.05, 0),
  },
  {
    start: new THREE.Vector3(0, 0.05, 0),
    control: new THREE.Vector3(0.7, -0.82, -0.08),
    end: new THREE.Vector3(1.75, 0.48, 0),
  },
  {
    start: new THREE.Vector3(-1.75, -0.55, -0.12),
    control: new THREE.Vector3(-0.1, -1.02, -0.15),
    end: new THREE.Vector3(1.75, 0.48, -0.12),
  },
]

export default function WorkflowScene() {
  const mountRef = useRef(null)

  useEffect(() => {
    const host = mountRef.current
    if (!host) return undefined

    let renderer
    let frameId
    const geometries = []
    const materials = []
    const particles = []

    try {
      const scene = new THREE.Scene()
      const camera = new THREE.PerspectiveCamera(42, 1, 0.1, 50)
      camera.position.set(0, 0, 6.4)

      renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true })
      renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5))
      renderer.setClearColor(0x000000, 0)
      host.appendChild(renderer.domElement)

      const group = new THREE.Group()
      scene.add(group)
      scene.add(new THREE.AmbientLight(0xffffff, 2.2))
      const keyLight = new THREE.PointLight(0xb6d957, 20, 12)
      keyLight.position.set(-2, 2, 4)
      scene.add(keyLight)

      const nodeMaterial = new THREE.MeshStandardMaterial({
        color: 0x182b2a,
        roughness: 0.34,
        metalness: 0.36,
      })
      const ringMaterial = new THREE.MeshStandardMaterial({
        color: 0xb9d75c,
        roughness: 0.3,
        metalness: 0.2,
      })
      const flowMaterial = new THREE.MeshStandardMaterial({
        color: 0x9ebd48,
        roughness: 0.4,
        metalness: 0.15,
        transparent: true,
        opacity: 0.64,
      })
      const particleMaterial = new THREE.MeshBasicMaterial({ color: 0xd7f588 })
      materials.push(nodeMaterial, ringMaterial, flowMaterial, particleMaterial)

      const nodeGeometry = new THREE.IcosahedronGeometry(0.25, 2)
      const ringGeometry = new THREE.TorusGeometry(0.37, 0.012, 8, 64)
      geometries.push(nodeGeometry, ringGeometry)

      const nodePositions = [
        new THREE.Vector3(-1.75, -0.55, 0),
        new THREE.Vector3(0, 0.05, 0),
        new THREE.Vector3(1.75, 0.48, 0),
      ]

      nodePositions.forEach((position, index) => {
        const node = new THREE.Mesh(nodeGeometry, nodeMaterial)
        node.position.copy(position)
        node.scale.setScalar(index === 1 ? 1.16 : 0.88)
        group.add(node)

        const ring = new THREE.Mesh(ringGeometry, ringMaterial)
        ring.position.copy(position)
        ring.rotation.set(index * 0.22, index * 0.36, Math.PI / 3)
        group.add(ring)
      })

      flowDefinitions.forEach((definition, index) => {
        const curve = new THREE.QuadraticBezierCurve3(
          definition.start,
          definition.control,
          definition.end,
        )
        const tubeGeometry = new THREE.TubeGeometry(curve, 64, index === 2 ? 0.008 : 0.014, 8, false)
        geometries.push(tubeGeometry)
        group.add(new THREE.Mesh(tubeGeometry, flowMaterial))

        const particleGeometry = new THREE.SphereGeometry(index === 2 ? 0.045 : 0.06, 14, 14)
        geometries.push(particleGeometry)
        const particle = new THREE.Mesh(particleGeometry, particleMaterial)
        group.add(particle)
        particles.push({ curve, mesh: particle, offset: index / flowDefinitions.length })
      })

      const resize = () => {
        const { width, height } = host.getBoundingClientRect()
        if (!width || !height) return
        renderer.setSize(width, height, false)
        camera.aspect = width / height
        camera.position.z = width < 440 ? 7.2 : 6.4
        camera.updateProjectionMatrix()
      }

      const observer = new ResizeObserver(resize)
      observer.observe(host)
      resize()

      const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
      const renderFrame = (time = 0) => {
        if (!reducedMotion) {
          const progress = time * 0.00012
          group.rotation.y = Math.sin(progress) * 0.08
          group.rotation.x = Math.cos(progress * 0.8) * 0.025
          particles.forEach(({ curve, mesh, offset }) => {
            const position = (progress * 1.5 + offset) % 1
            mesh.position.copy(curve.getPoint(position))
          })
        } else {
          particles.forEach(({ curve, mesh, offset }) => {
            mesh.position.copy(curve.getPoint(offset))
          })
        }

        renderer.render(scene, camera)
        if (!reducedMotion) frameId = window.requestAnimationFrame(renderFrame)
      }
      renderFrame()

      return () => {
        observer.disconnect()
        window.cancelAnimationFrame(frameId)
        geometries.forEach((geometry) => geometry.dispose())
        materials.forEach((material) => material.dispose())
        renderer.dispose()
        renderer.domElement.remove()
      }
    } catch (error) {
      console.warn('Visualizzazione 3D non disponibile:', error)
      host.dataset.fallback = 'true'
      return () => {
        if (renderer) {
          window.cancelAnimationFrame(frameId)
          geometries.forEach((geometry) => geometry.dispose())
          materials.forEach((material) => material.dispose())
          renderer.dispose()
          renderer.domElement.remove()
        }
      }
    }
  }, [])

  return (
    <div aria-hidden="true" className="workflow-scene" ref={mountRef}>
      <div className="workflow-scene__grid" />
    </div>
  )
}
