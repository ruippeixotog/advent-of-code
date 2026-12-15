import scala.io.Source

object Day11 extends App {
  sealed trait Instr
  case class IAdd(num: Long, cond: Option[("<" | ">", Long)]) extends Instr
  case class ISub(num: Long, cond: Option[("<" | ">", Long)]) extends Instr

  val regexAdd = raw"acc = acc \+ ([0-9-]+)(?: if acc (>|<) ([0-9-]+))?".r
  val regexSub = raw"acc = ([0-9-]+) - acc(?: if acc (>|<) ([0-9-]+))?".r

  val in = Source.fromFile("day11.in").getLines.map {
    case regexAdd(num, condOp, cond) =>
      IAdd(num.toLong, Option(condOp).map(op => (op.asInstanceOf["<" | ">"], cond.toLong)))
    case regexSub(num, condOp, cond) =>
      ISub(num.toLong, Option(condOp).map(op => (op.asInstanceOf["<" | ">"], cond.toLong)))
  }.toList

  sealed trait DomainTree {
    def size: Long
    def min: Option[Long]
    def max: Option[Long]

    def -(num: Long): DomainTree
    def `unary_-`: DomainTree
    def above(num: Long): DomainTree
    def below(num: Long): DomainTree
    def ++(other: DomainTree): DomainTree = DomainConcat(this, other)
  }

  case object EmptyDomain extends DomainTree {
    def size = 0
    def min = None
    def max = None

    def -(num: Long) = this
    def `unary_-` = this
    def above(num: Long) = this
    def below(num: Long) = this
  }

  case class DomainLeaf(value: Long) extends DomainTree {
    def size = 1
    def min = Some(value)
    def max = Some(value)

    def -(num: Long) = DomainLeaf(value - num)
    def `unary_-` = DomainLeaf(-value)
    def above(num: Long) = if (value > num) this else EmptyDomain
    def below(num: Long) = if (value < num) this else EmptyDomain
  }

  case class DomainConcat(
      left: DomainTree,
      right: DomainTree,
      min: Option[Long],
      max: Option[Long],
      pendingOp: DomainTree => DomainTree = identity
  ) extends DomainTree {
    val size = left.size + right.size

    def -(num: Long) =
      copy(left, right, min.map(_ - num), max.map(_ - num), node => pendingOp(node) - num)

    def `unary_-` = copy(right, left, max.map(-_), min.map(-_), node => -pendingOp(node))

    def above(num: Long) = {
      val newRight = pendingOp(right)
      if (newRight.min.exists(_ <= num)) newRight.above(num)
      else DomainConcat(pendingOp(left).above(num), newRight)
    }

    def below(num: Long) = -((-this).above(-num))
  }

  object DomainConcat {
    def apply(left: DomainTree, right: DomainTree): DomainConcat =
      DomainConcat(left, right, left.min.orElse(right.min), right.max.orElse(left.max))
  }

  def runForward(acc: Long): Long = in.foldLeft(acc) {
    case (acc, IAdd(num, None)) => acc + num
    case (acc, IAdd(num, Some(">", cond))) => if (acc > cond) acc + num else acc
    case (acc, IAdd(num, Some("<", cond))) => if (acc < cond) acc + num else acc
    case (acc, ISub(num, None)) => num - acc
    case (acc, ISub(num, Some(">", cond))) => if (acc > cond) num - acc else acc
    case (acc, ISub(num, Some("<", cond))) => if (acc < cond) num - acc else acc
  }

  def runBackward(res: Long): DomainTree = in.foldRight[DomainTree](DomainLeaf(res)) {
    case (IAdd(num, None), dom) => dom - num
    case (IAdd(num, Some(">", cond)), dom) => dom.below(cond + 1) ++ (dom - num).above(cond)
    case (IAdd(num, Some("<", cond)), dom) => (dom - num).below(cond) ++ dom.above(cond - 1)
    case (ISub(num, None), dom) => -(dom - num)
    case (ISub(num, Some(">", cond)), dom) => dom.below(cond + 1) ++ (-(dom - num)).above(cond)
    case (ISub(num, Some("<", cond)), dom) => (-(dom - num)).below(cond) ++ dom.above(cond - 1)
  }

  println(runForward(2026L))
  println(runBackward(2026L).size)
}
