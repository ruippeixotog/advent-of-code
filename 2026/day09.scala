import scala.io.Source

class UnionFind(szI: Int, szJ: Int) {
  private val n = szI * szJ
  private val group = Array.range(0, n)
  private val sizes = Array.fill(n)(1)

  def union(p1: (Int, Int), p2: (Int, Int)): Boolean = {
    val rootP1 = find(p1)
    val rootP2 = find(p2)
    if (rootP1 != rootP2) {
      group(rootP1) = rootP2
      sizes(rootP2) += sizes(rootP1)
      true
    } else false
  }

  def size(p: (Int, Int)): Int = sizes(find(p))

  def find(p: (Int, Int)): Int = {
    val idx = p._1 * szJ + p._2
    if (group(idx) == idx) idx
    else {
      group(idx) = find((group(idx) / szJ, group(idx) % szJ))
      group(idx)
    }
  }
}

object Day09 extends App {
  val di = Vector(0, -1, 0, 1)
  val dj = Vector(1, 0, -1, 0)

  class Grid private (private var cells: Vector[Vector[Option[Set[Int]]]]) {
    private val numTraces =
      cells.length * cells(0).length - cells.iterator.flatten.count(_ == Some(Set()))
    private val filledCell = iterator.filter(_._2.exists(_.nonEmpty)).next()._1

    val uf = new UnionFind(cells.length, cells(0).length)
    for (((i, j), conns) <- iterator; d <- conns.toSeq.flatten)
      uf.union((i, j), (i + di(d), j + dj(d)))

    def isValid(i: Int, j: Int): Boolean =
      i >= 0 && i < cells.length && j >= 0 && j < cells(i).length

    def apply(i: Int, j: Int): Option[Set[Int]] = cells(i)(j)

    def iterator: Iterator[((Int, Int), Option[Set[Int]])] =
      for (i <- cells.indices.iterator; j <- cells(i).indices) yield ((i, j), cells(i)(j))

    def neighbors(i: Int, j: Int): Seq[((Int, Int), Int)] =
      (0 until 4).map(d => ((i + di(d), j + dj(d)), d))
        .filter { case ((ni, nj), _) => isValid(ni, nj) }

    def group(i: Int, j: Int): Int = uf.find((i, j))

    def isFullyConnected(): Boolean = uf.size(filledCell) == numTraces

    def update(i: Int, j: Int, dirs: Set[Int]): Unit = {
      assert(dirs.size == 2)
      cells = cells.updated(i, cells(i).updated(j, Some(dirs)))
      dirs.foreach { d => uf.union((i, j), (i + di(d), j + dj(d))) }
    }

    def cost(): Long =
      iterator.collect { case ((i, j), Some(set)) => baseCost(set) * (1L + i + 1000L * j) }.sum

    private def baseCost(connects: Set[Int]): Long = connects.toList.sorted match {
      case List(1, 3) => 2
      case List(0, 2) => 3
      case List(0, 3) => 5
      case List(2, 3) => 7
      case List(0, 1) => 11
      case List(1, 2) => 13
      case _ => 0
    }
  }

  object Grid {
    def apply(cellsStr: Seq[String]): Grid = new Grid(cellsStr.map(_.map {
      case '.' => None
      case '#' => Some(Set())
      case '|' => Some(Set(1, 3))
      case '-' => Some(Set(0, 2))
      case 'F' => Some(Set(0, 3))
      case '7' => Some(Set(2, 3))
      case 'L' => Some(Set(0, 1))
      case 'J' => Some(Set(1, 2))
    }.toVector).toVector)
  }

  def fillGrid(avoidClosedLoop: Boolean): Unit = {
    var changed = true
    while (changed) {
      changed = false
      for (((i, j), conns) <- grid.iterator; if conns.isEmpty) {
        val (connects, candidates) = grid.neighbors(i, j)
          .filter { case ((ni, nj), d) => grid(ni, nj).forall(_.contains((d + 2) % 4)) }
          .partition { case ((ni, nj), _) => grid(ni, nj).isDefined }

        val validCandidates =
          if (!avoidClosedLoop || grid.isFullyConnected()) candidates
          else candidates.filter { case ((ni, nj), _) => grid.group(i, j) != grid.group(ni, nj) }

        val choice =
          if (connects.length == 2) Some(connects)
          else if (connects.length + validCandidates.length == 2) Some(connects ++ validCandidates)
          else None

        choice.foreach { c =>
          grid.update(i, j, c.map(_._2).toSet)
          changed = true
        }
      }
    }
  }

  val in = Source.fromFile("day09.in").getLines.toSeq
  val grid = Grid(in)

  fillGrid(avoidClosedLoop = false)
  println(grid.cost())

  fillGrid(avoidClosedLoop = true)
  println(grid.cost())
}
