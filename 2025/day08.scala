import scala.io.Source
import scala.collection.mutable

class UnionFind(n: Int) {
  private val group = Array.range(0, n)
  private val sizes = Array.fill(n)(1)

  def union(x: Int, y: Int): Boolean = {
    val rootX = find(x)
    val rootY = find(y)
    if (rootX != rootY) {
      group(rootX) = rootY
      sizes(rootY) += sizes(rootX)
      true
    } else false
  }

  def size(x: Int): Int = sizes(find(x))

  def find(x: Int): Int =
    if (group(x) == x) x
    else {
      group(x) = find(group(x))
      group(x)
    }
}

object Day08 extends App {
  val in = Source.fromFile("day08.in").getLines.map { case s"$x,$y,$z" =>
    (x.toInt, y.toInt, z.toInt)
  }.toVector

  def distBetween(i: Int, j: Int): Long = {
    val (x1, y1, z1) = in(i)
    val (x2, y2, z2) = in(j)
    Math.pow(x1 - x2, 2).toLong + Math.pow(y1 - y2, 2).toLong + Math.pow(z1 - z2, 2).toLong
  }

  val uf = new UnionFind(in.length)

  val q = mutable.PriorityQueue[(Long, Int, Int)]()(using Ordering.by(-_._1))
  for (i <- in.indices; j <- (i + 1) until in.length) {
    q += ((distBetween(i, j), i, j))
  }

  def processNext(): Option[(Int, Int)] = {
    val (_, i, j) = q.dequeue()
    if (uf.union(i, j)) Some((i, j)) else None
  }

  (1 to 1000).foreach(_ => processNext())
  val groupSizes = in.indices.groupMapReduce(uf.find)(_ => 1)(_ + _).toList.sortBy(-_._2)
  println(groupSizes.take(3).map(_._2).product)

  val (lastI, lastJ) = Iterator.continually(())
    .takeWhile(_ => uf.size(0) < in.length)
    .flatMap(_ => processNext()).toList.last

  println(in(lastI)._1 * in(lastJ)._1)
}
