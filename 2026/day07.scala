import scala.collection.mutable
import scala.io.Source

object Day07 extends App {

  case class Frac private (num: Int, den: Int) {
    def +(other: Frac): Frac = Frac(num * other.den + other.num * den, den * other.den)
    def *(other: Frac): Frac = Frac(num * other.num, den * other.den)
    def /(other: Frac): Frac = Frac(num * other.den, den * other.num)
    def toInt = (num / den).toInt
  }

  object Frac {
    private def gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

    def apply(num: Int, den: Int): Frac = {
      val g = gcd(num, den)
      new Frac(num / g, den / g)
    }

    given intToFrac: Conversion[Int, Frac] with
      def apply(x: Int): Frac = Frac(x, 1)
  }

  case class Loc(x: Frac, y: Frac) {
    def +(other: Loc): Loc = Loc(x + other.x, y + other.y)
    def *(mult: Frac): Loc = Loc(x * mult, y * mult)
    def /(div: Frac): Loc = Loc(x / div, y / div)
    def toIntPair = (x.toInt, y.toInt)
  }

  case class LinearExpr private (mx: Map[String, Frac], b: Loc) {
    def +(other: LinearExpr): LinearExpr = LinearExpr(
      mx ++ other.mx.map { case (k, v) => k -> (v + mx.getOrElse(k, Frac(0, 1))) }.toMap,
      b + other.b
    )
    def *(mult: Frac): LinearExpr = LinearExpr(mx.view.mapValues(_ * mult).toMap, b * mult)

    def solveFor(name: String): LinearExpr = {
      val coeff = mx(name)
      LinearExpr(mx.mapValues(_ / coeff * -1).toMap - name, b / coeff * -1)
    }

    def replace(name: String, expr: LinearExpr): LinearExpr = {
      val mult = mx.getOrElse(name, Frac(0, 1))
      LinearExpr(mx - name, b) + (expr * mult)
    }
  }

  object LinearExpr {
    def apply(mx: Map[String, Frac], b: Loc): LinearExpr =
      new LinearExpr(mx.filter(_._2 != Frac(0, 1)), b)
  }

  case class EqSystem(eqs: List[LinearExpr]) {
    lazy val solution: Map[String, Loc] = {
      var pass1 = List[(String, LinearExpr)]()
      eqs.foreach { eq =>
        val resolved = pass1.foldRight(eq) { case ((name, expr), acc) => acc.replace(name, expr) }
        val name = resolved.mx.keys.head
        pass1 = (name -> resolved.solveFor(name)) :: pass1
      }

      var pass2 = List[(String, LinearExpr)]()
      pass1.foreach { (name, expr) =>
        val resolved = pass2.foldRight(expr) { case ((name, lexpr), acc) =>
          acc.replace(name, lexpr)
        }
        pass2 = (name -> resolved) :: pass2
      }
      pass2.filter(_._2.mx.isEmpty).map { case (name, expr) => name -> expr.b }.toMap
    }
  }

  // ---------------------

  val in = Source.fromFile("day07.in").getLines.map {
    case s"$loc is at $x,$y" => LinearExpr(Map(loc -> -1), Loc(x.toInt, y.toInt))
    case s"$loc is $dx,$dy from $from" =>
      LinearExpr(Map(loc -> -1, from -> 1), Loc(dx.toInt, dy.toInt))
    case s"$loc is between $loc1 and $loc2" =>
      LinearExpr(Map(loc -> -2, loc1 -> 1, loc2 -> 1), Loc(0, 0))
  }.toList

  val eqSystem = EqSystem(in)
  val sol = eqSystem.solution.mapValues(_.toIntPair)
  println(sol("SHOVEL"))
  println(sol("X"))
}
