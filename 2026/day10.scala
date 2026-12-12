import scala.collection.mutable
import scala.io.Source

object Day10 extends App {
  val di = Vector(0, -1, 0, 1)
  val dj = Vector(1, 0, -1, 0)

  val in = Source.fromFile("day10.in").mkString.split("\n\n").map(_.split("\n").toVector)

  def allDists(grid: Vector[String], i0: Int, j0: Int): Map[(Int, Int), Int] = {
    val visited = Array.fill(grid.length, grid(0).length)(false)
    val queue = mutable.Queue((i0, j0, 0))
    val dists = mutable.Map[(Int, Int), Int]()

    while (queue.nonEmpty) {
      val (i, j, dist) = queue.dequeue()
      if (grid(i)(j) != '#' && !visited(i)(j)) {
        visited(i)(j) = true
        dists((i, j)) = dist
        for (d <- 0 until 4) {
          queue.enqueue((i + di(d), j + dj(d), dist + 1))
        }
      }
    }
    dists.toMap
  }

  def aStar(grid: Vector[String], ps0: List[(Int, Int)], distsToGoal: Map[(Int, Int), Int]): Int = {
    def h(ps: List[(Int, Int)]): Int = ps.map(distsToGoal).max

    val visited = mutable.Set[List[(Int, Int)]]()
    val queue = mutable.PriorityQueue((h(ps0), 0, ps0))(using Ordering.by(-_._1))

    while (queue.nonEmpty) {
      val (_, dist, ps) = queue.dequeue()
      if (h(ps) == 0) return dist
      else if (!visited(ps)) {
        visited(ps) = true
        for (d <- 0 until 4) {
          val newPs = ps.map { (i, j) =>
            if (grid(i + di(d))(j + dj(d)) != '#') (i + di(d), j + dj(d))
            else (i, j)
          }
          queue.enqueue((dist + 1 + h(newPs), dist + 1, newPs))
        }
      }
    }
    -1
  }

  val (sols1, sols2) = in.map { grid =>
    val inits =
      for (i <- grid.indices.toList; j <- grid(0).indices; if grid(i)(j) == '@') yield (i, j)
    val goals =
      for (i <- grid.indices.toList; j <- grid(0).indices; if grid(i)(j) == 'S') yield (i, j)
    val distsToGoal = goals.map { (gi, gj) => allDists(grid, gi, gj) }.reduce(_ ++ _)

    (inits.map(distsToGoal).sum.toLong, aStar(grid, inits, distsToGoal).toLong)
  }.unzip

  println(sols1.product)
  println(sols2.product)
}
